# La copia diaria que lanza Render (render.yaml). También sirve en local: trae las herramientas de PostgreSQL 15.
FROM postgres:15-alpine
RUN apk add --no-cache aws-cli
COPY copia-base.sh restaurar-base.sh /usr/local/bin/
USER postgres
WORKDIR /tmp
CMD ["copia-base.sh"]
