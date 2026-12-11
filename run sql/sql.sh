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
WRAPPER="/tmp/sqlwrap_$NAME"

cat > /tmp/sql_settings.sql <<'EOF'
SET PAGESIZE 100
SET LINESIZE 200
SET COLSEP ' | '
SET TRIMSPOOL ON
COLUMN AUTHOR_NAME FORMAT A25
COLUMN COUNTRY FORMAT A18
COLUMN BIRTH_DATE FORMAT A12
EOF

{
  cat /tmp/sql_settings.sql
  cat "$FILE"
  echo ""
  echo "EXIT;"
} > "$WRAPPER"

docker cp "$WRAPPER" oracle-db:/tmp/"$NAME" && \
docker exec -i oracle-db sqlplus -S APP_USER/App_1234@localhost/FREEPDB1 @/tmp/"$NAME"

rm -f "$WRAPPER" /tmp/sql_settings.sql