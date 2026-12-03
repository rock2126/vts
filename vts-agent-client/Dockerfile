FROM nginx:1.26.3
VOLUME /tmp
ENV LANG en_US.UTF-8
COPY nginx.conf /etc/nginx/nginx.conf
ADD ./dist/ /usr/share/nginx/html/
EXPOSE 80
EXPOSE 443
