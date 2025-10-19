#!/bin/bash

#定数：
ENCRYPT_COMMAND="./gradle/gradlew crypt -Pencrypt="

#変数：
tools_dir=$(dirname ${BASH_SOURCE[0]})
bcc_root_dir="${tools_dir}/../"
input_file="$(pwd)/$1"
output_file="$(pwd)/$2"
flags=$3
line_count=0

if [[ -z "$1" ]]; then
	echo "Usage:
	encrypt_batch.sh [Input file] [Output file(Optional)] [-flags(Optional)]

	flags:
		-f: Overwrite output file."
	exit 0
fi

#準備
if [ -f "$input_file" ]; then
	if [ -f "$output_file" ]; then
		if [ "$flags" == "-f" ]; then
			eval "truncate -s 0 ${output_file}"
		else
			echo "ERROR: Output file [${output_file}] exists."
			exit 1
		fi
	fi
else
	echo "ERROR: Input file [${input_file}] does not exist."
	exit 1
fi

#実行：
printf "**** Running batch encryption: ...\n"

pushd ${bcc_root_dir} &> /dev/null

while IFS='' read -r line || [[ -n "$line" ]]; do
	line_count=$((line_count+1))
	printf "${line_count}.	${line}\n	-> "

	if [ "${line}" = $'\r' ]; then
		result=""
	else
		result=$(${ENCRYPT_COMMAND}"${line}" | sed -n 3p)  &> /dev/null
	fi

	if [ ! -z "$2" ]; then
		echo "$result" >> $output_file
	fi

	printf "[$result]\n"
done < "$input_file"
popd &> /dev/null

printf "**** Finished.\n"
