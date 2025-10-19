#!/bin/bash

#定数：
PMD_RUN_PATH="pmd/pmd-bin-5.4.1/bin/run.sh"
RELATIVE_TARGET_PATH="../bcc/src/main/java/jp/cloudcasting/bijin/"
PMD_PMD_RULESETS="rulesets/internal/all-java.xml"
PMD_CPD_MINIMUM_TOKENS=50

#変数：
mode=$1
tools_dir=$(dirname ${BASH_SOURCE[0]})
pmd_pmd_command="sh ${tools_dir}/${PMD_RUN_PATH} pmd -d ${tools_dir}/${RELATIVE_TARGET_PATH} -f text -R ${PMD_PMD_RULESETS} -language java"
pmd_cpd_command="sh ${tools_dir}/${PMD_RUN_PATH} cpd --minimum-tokens ${PMD_CPD_MINIMUM_TOKENS} --files ${tools_dir}/${RELATIVE_TARGET_PATH} --language java"

#実行：
printf "**** Running PMD checks ...\n"

echo "******** PMD(PMD)："

echo $pmd_pmd_command
if [ "$mode" == "-summary" ]; then
	echo "Issue count: [$(${pmd_pmd_command} | wc -l)]"
else
	echo "$(${pmd_pmd_command})"
fi

echo "${PADDING} PMD(CPD)："
 
if [ "$mode" == "-summary" ]; then
	echo "Issue count: [$(${pmd_cpd_command} | grep "duplication in the following files:" | wc -l)]"
else
	echo "$(${pmd_cpd_command})"
fi

printf "**** Finished.\n"
