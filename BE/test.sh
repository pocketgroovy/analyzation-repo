#!/bin/bash

bcc_root_dir=$(dirname ${BASH_SOURCE[0]})
test_command="${bcc_root_dir}/gradlew bcc:test -i"

#実行：
$test_command
