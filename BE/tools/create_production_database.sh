#!/bin/bash

#定数：
RELATIVE_SQL_PATH="../generated/database"
USERNAME="bijin"
PASSWORD="bijin"
DATABASE="bijincloudcasting"

#変数：
tools_dir=$(dirname ${BASH_SOURCE[0]})
absolute_sql_path="${tools_dir}/${RELATIVE_SQL_PATH}"
mysql_command="mysql -u${USERNAME} -p${PASSWORD} "
drop_command="${mysql_command}-e \"DROP DATABASE IF EXISTS ${DATABASE}\""

#実行：
pushd ${absolute_sql_path} &> /dev/null
printf "**** Starting ..\n"
eval $drop_command
printf "Database dropped ..\n"
eval "${mysql_command}-e \"CREATE SCHEMA IF NOT EXISTS ${DATABASE} DEFAULT CHARACTER SET utf8mb4;\""
printf "** Database recreated ..\n"
eval "${mysql_command}bijincloudcasting < bcc_database-20160329-142518.dmp"
printf "** Production dump applied ..\n"
eval "${mysql_command}< 07_PATCH_1_3.sql"
printf "** Patch 1.3(Part 1) applied ..\n"
eval "${mysql_command}< 08_PRODUCTION_DATA.sql"
printf "** Production data patch applied ..\n"
eval "${mysql_command}< 09_PATCH_1_3.sql"
printf "** Patch 1.3(Part 2) applied .\n"
popd &> /dev/null

printf "**** All finished.\n"
