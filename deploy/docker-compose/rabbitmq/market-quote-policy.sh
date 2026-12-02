#!/bin/sh
# Run once per RabbitMQ vhost after startup; policies survive broker restarts.
set -eu
exec docker exec "${1:?expected RabbitMQ container name}" rabbitmqctl set_policy \
  --vhost "${2:-/}" --apply-to queues --priority 10 vts-market-quotes \
  '^mqtt-subscription-vts-market-ws-.*qos1$' \
  '{"message-ttl":5000,"max-length":10000,"overflow":"drop-head"}'
