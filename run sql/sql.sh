#!/bin/bash
# usage: ./sql.sh /path/to/file.sql

if [ -z "$1" ]; then
  echo "usage: $0 <path-to-sql-file>"
  exit 1
fi

FILE="$1"

if [ ! -f "$FILE" ]; then
  echo "File not found: $FILE"
  exit 1
fi

NAME=$(basename "$FILE")

docker cp "$FILE" oracle-db:/tmp/"$NAME" && \
docker exec -i oracle-db sqlplus -S APP_USER/App_1234@localhost/FREEPDB1 @/tmp/"$NAME"