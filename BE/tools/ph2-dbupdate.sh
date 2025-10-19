#!/bin/bash

#定数：
RELATIVE_SQL_PATH="../generated/database"
USERNAME="tstusr"
PASSWORD="testuser"
DATABASE="bijincloudcasting"
DBSERVER="-h TDBSVR"

#変数：
tools_dir=$(dirname ${BASH_SOURCE[0]})
absolute_sql_path="${tools_dir}/${RELATIVE_SQL_PATH}"
mysql_command="mysql -u${USERNAME} -p${PASSWORD} ${DBSERVER} ${DATABASE} "
drop_command="${mysql_command}-e \"DROP DATABASE IF EXISTS ${DATABASE}\""
first=true

#実行：
printf "**** Recreating database ...\n"

pushd ${absolute_sql_path} &> /dev/null

printf "     Dropping database ... "
eval $drop_command
printf "done.\n"

for file in *.sql; do
	command="${mysql_command}"

	if [ "$first" = "true" ]; then
		first=false
	else
		command="${command}${DATABASE} "
	fi

	printf "     Processing: [$file] ... "

	if [[ $file = *"PRODUCTION"* ]]; then
		printf "skipped(contains \"PRODUCTION\")\n"
	else
		if eval "${command}< ${file}"; then
			printf "done.\n"
		else
			popd &> /dev/null
			printf "\n\n**** ERROR!\n"
			exit 1
		fi
	fi
done
popd &> /dev/null

printf "**** All finished.\n"
