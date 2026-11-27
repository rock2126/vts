FROM golang:1.25-alpine AS build
RUN go mod download github.com/minio/minio@v0.0.0-20251015172955-9e49d5e7a648 && \
    cd "$(go env GOMODCACHE)/github.com/minio/minio@v0.0.0-20251015172955-9e49d5e7a648" && \
    CGO_ENABLED=0 go build -p 2 -trimpath -o /out/minio .

FROM alpine:3.22
COPY --from=build /out/minio /usr/local/bin/minio
ENTRYPOINT ["minio"]
