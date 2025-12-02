#!/bin/bash

# Stellux GCE Deployment Script
# This script prepares the GCE instance for Stellux deployment

set -e

echo "================================"
echo "Stellux GCE Deployment Setup"
echo "================================"

# Configuration
STELLUX_DIR="/opt/stellux"
DATA_DIR="$STELLUX_DIR/data"
LOGS_DIR="$STELLUX_DIR/logs"

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored messages
print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

# Check if running as root
if [[ $EUID -ne 0 ]]; then
   print_error "This script must be run as root"
   exit 1
fi

# Update system
print_info "Updating system packages..."
apt-get update
apt-get upgrade -y

# Install Docker
print_info "Installing Docker..."
if ! command -v docker &> /dev/null; then
    curl -fsSL https://get.docker.com -o get-docker.sh
    sh get-docker.sh
    rm get-docker.sh
    
    # Start and enable Docker
    systemctl start docker
    systemctl enable docker
    print_info "Docker installed successfully"
else
    print_info "Docker is already installed"
fi

# Install Docker Compose
print_info "Installing Docker Compose..."
if ! command -v docker-compose &> /dev/null; then
    DOCKER_COMPOSE_VERSION="v2.24.0"
    curl -L "https://github.com/docker/compose/releases/download/${DOCKER_COMPOSE_VERSION}/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
    chmod +x /usr/local/bin/docker-compose
    ln -sf /usr/local/bin/docker-compose /usr/bin/docker-compose
    print_info "Docker Compose installed successfully"
else
    print_info "Docker Compose is already installed"
fi

# Install Google Cloud SDK
print_info "Installing Google Cloud SDK..."
if ! command -v gcloud &> /dev/null; then
    echo "deb [signed-by=/usr/share/keyrings/cloud.google.gpg] https://packages.cloud.google.com/apt cloud-sdk main" | tee -a /etc/apt/sources.list.d/google-cloud-sdk.list
    curl https://packages.cloud.google.com/apt/doc/apt-key.gpg | apt-key --keyring /usr/share/keyrings/cloud.google.gpg add -
    apt-get update
    apt-get install -y google-cloud-sdk
    print_info "Google Cloud SDK installed successfully"
else
    print_info "Google Cloud SDK is already installed"
fi

# Create directory structure
print_info "Creating directory structure..."
mkdir -p "$STELLUX_DIR"
mkdir -p "$DATA_DIR"/{nacos,mysql,redis}/{data,logs}
mkdir -p "$LOGS_DIR"/{blade-gateway,blade-auth,blade-admin,blade-system,trade-core,trade-websocket}

# Set permissions
print_info "Setting permissions..."
chown -R 1000:1000 "$STELLUX_DIR"
chmod -R 755 "$STELLUX_DIR"

# Create systemd service for Stellux
print_info "Creating systemd service..."
cat > /etc/systemd/system/stellux.service << 'EOF'
[Unit]
Description=Stellux Trading Platform
Requires=docker.service
After=docker.service

[Service]
Type=oneshot
RemainAfterExit=yes
WorkingDirectory=/opt/stellux
ExecStart=/usr/local/bin/docker-compose -f docker-compose.gce.yml up -d
ExecStop=/usr/local/bin/docker-compose -f docker-compose.gce.yml down
TimeoutStartSec=0

[Install]
WantedBy=multi-user.target
EOF

systemctl daemon-reload
print_info "Systemd service created"

# Configure firewall
print_info "Configuring firewall..."
if command -v ufw &> /dev/null; then
    ufw allow 8000/tcp  # Gateway
    ufw allow 8100/tcp  # Auth
    ufw allow 7002/tcp  # Admin
    ufw allow 8848/tcp  # Nacos
    ufw allow 6001/tcp  # Trade Core
    ufw allow 6004/tcp  # Trade WebSocket
    print_info "Firewall rules added"
fi

# Download docker-compose configuration
print_info "Setting up deployment files..."
cd "$STELLUX_DIR"

# Create .env file if not exists
if [ ! -f .env ]; then
    cat > .env << 'ENVEOF'
GCP_PROJECT_ID=stellux-production
GAR_LOCATION=us-central1
IMAGE_TAG=latest
MYSQL_ROOT_PASSWORD=change-this-password
REDIS_PASSWORD=change-this-password
SPRING_PROFILES_ACTIVE=prod
NACOS_NAMESPACE=stellux-prod
ENVEOF
    print_warning "Created .env file - PLEASE UPDATE THE PASSWORDS!"
fi

print_info "================================"
print_info "Setup completed successfully!"
print_info "================================"
echo ""
print_info "Next steps:"
echo "1. Configure Google Cloud credentials:"
echo "   gcloud auth login"
echo "   gcloud auth configure-docker $GAR_LOCATION-docker.pkg.dev"
echo ""
echo "2. Update environment variables in: $STELLUX_DIR/.env"
echo ""
echo "3. Copy docker-compose.gce.yml to: $STELLUX_DIR/"
echo ""
echo "4. Start services:"
echo "   systemctl start stellux"
echo ""
echo "5. Check status:"
echo "   systemctl status stellux"
echo "   docker ps"
echo ""
print_info "Logs location: $LOGS_DIR"
print_info "Data location: $DATA_DIR"
