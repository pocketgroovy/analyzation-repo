#!/bin/bash

bcc_root_dir=$(dirname ${BASH_SOURCE[0]})
bootrun_command="${bcc_root_dir}/gradlew bcc:bootRun"

#実行：
$bootrun_command
