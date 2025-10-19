(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('PaymentProductionDetailManagementController', ['errorHandler', '$scope', '$modal', '$q', 'prefectureValue', 'adminPaymentStatementProductionMonthResource', 'adminPaymentStatementProductionResource', 'bootstrapModal', '$window',
        function(errorHandler, $scope, $modal, $q, prefectureValue, adminPaymentStatementProductionMonthResource, adminPaymentStatementProductionResource, bootstrapModal, $window) {
            var ctrl = this;
            ctrl.uploadingPaymentStatement = false;
            ctrl.uploadingPaymentStatementNew = false;
            ctrl.uploadingPaymentStatementMonth = false;
            ctrl.uploadingPaymentStatementMonthNew = false;
 ctrl.uploadingPaymentStatement = false;
            ctrl.uploadingPaymentStatementNew = false;
            ctrl.uploadingPaymentStatementMonth = false;
            ctrl.uploadingPaymentStatementMonthNew = false;
            ctrl.errCommonEnum = {
             "CSV_HAS_WRONG_FILE_FORMAT": "ファイル形式がCSVでなければなりません。",
                "CSV_HAS_WRONG_ENCODING": "取込ファイルのエンコーディングが正しくありません。 Shift-JISに変更してください。",
                "CSV_HAS_WRONG_CAPACITY": "取込ファイルのファイルが最大サイズを超えています。最大サイズが2.5MBのファイルをご選択ください。",
                "CSV_HAS_NO_DATA": "取込ファイルにデータがありません。データ有りのファイルを選択して、ご登録ください。",
                "CSV_COLUMN_HEADER_HAS_WRONG_NUMBER": "CSVファイルのヘッダー（1行目）にカラム数が足りません。再確認してください。",
                "CSV_COLUMN_HEADER_HAS_WRONG_NAME_FORMAT": "CSVファイルのカラム名（1行目）が正しくありません。再確認してください。",
                "NUMBER_OF_DATA_FIELDS_DOES_NOT_MATCH_NUMBER_OF_HEADERS": "CSVファイルのカラム数がヘッダーに一致しません。エラーが発生した最初の行は〇〇行目です。再確認してください。",
            };
            ctrl.errLineEnumCSVID = {
                commonLineError: {
                    LINE_HAS_WRONG_REQUIRED_NUMBER: "データ列数が不足しています。"
                },
                profileCode: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    PROFILE_CODE_IS_NOT_EXIST: "プロフィールコードはシステムに存在しません。"
                },
                paymentDate: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_FORMAT: "振込日の形式が正しくありません。"
                },
                settlementId: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                paymentAmount: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                withholdingTaxAmount: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                ccServiceUsageFee: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_IS_NOT_INTEGER: "10桁を超えています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "半角整数ではありません。"
                },
                productionCode : {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    "FIELD_HAS_WRONG_FORMAT":"プロダクションコードはシステムに存在しません。",
                    PRODUCTION_CODE_IS_NOT_EXIST:"プロダクションコードはシステムに存在しません。"
                },
                   totalTaxDeductionAmount :{
                    "FIELD_IS_BLANK": "必須フィールドの値が空になっています。",
                    "FIELD_IS_NOT_INTEGER":"半角整数ではありません。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",

                },
                amountWithheldAtSource: {
                    "FIELD_IS_BLANK":"必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",
                    "FIELD_IS_NOT_INTEGER":"半角整数ではありません。"

                },
                serviceFee: {
                    "FIELD_IS_BLANK": "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                paymentId:{
                     "FIELD_IS_BLANK": "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                }
            };
            ctrl.errLineEnumColName = {
                commonLineError: "All",
                profileCode: "プロフィールコード",
                paymentDate: "振込日",
                paymentAmount: "支払金額",
                serviceFee: "CCサービス利用料",
                productionCode :"プロダクションコード",
                amountWithheldAtSource:" 源泉徴収税額",
                paymentId:"決済ID",

            };
            ctrl.errLineEnumColNameMonth = {
                commonLineError: "All",
                profileCode: "プロフィールコード",
                paymentDate: "振込日",
                taxRegistrationNumber: "課税事業者登録番号",
                transactionDate: "取引日",
                totalPaymentAmount: "合計_支払金額",
                withholdingTaxAmountPayment: "うち消費税額_支払",
                transferFee: "振込手数料",
                withholdingTaxAmountSettlement: "うち消費税額_相殺",
                transactionBank: "振込先銀行",
                transactionBranch: "振込先支店",
                accountNumber:"口座番号",
                accountName: "口座名義（カナ）",
                productionCode :"プロダクションコード",
                totalTaxDeductionAmount:"合計_源泉徴収税額",
                sumCCServiceUsageFee:"合計_CCサービス利用料",
                depositCategory:"預金種目",

            };
            ctrl.errLineEnum = {
                commonLineError: {
                    "LINE_HAS_WRONG_REQUIRED_NUMBER": "データ列数が不足しています。"
                },
                profileCode: {
                    "FIELD_IS_BLANK": "必須フィールドの値が空になっています。",
                    "PROFILE_CODE_IS_NOT_EXIST": "プロフィールコードはシステムに存在しません。"
                },
                taxRegistrationNumber: {
                    "FIELD_HAS_WRONG_FORMAT": "課税事業者登録番号の形式が正しくありません。"
                },
                productionCode : {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    "FIELD_HAS_WRONG_FORMAT":"プロダクションコードはシステムに存在しません。",
                    PRODUCTION_CODE_IS_NOT_EXIST:"プロダクションコードはシステムに存在しません。"
                },
                transactionDate: {
                    "FIELD_IS_BLANK": "必須フィールドの値が空になっています。",
                    "FIELD_HAS_WRONG_REQUIRED_LENGTH": "50桁を超えています。"
                },
                paymentDate: {
                    "FIELD_IS_BLANK": "必須フィールドの値が空になっています。",
                    "FIELD_HAS_WRONG_FORMAT": "振込日の形式が正しくありません。"
                },
                amountWithheldAtSource: {
                    "FIELD_IS_BLANK":"必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",
                    "FIELD_IS_NOT_INTEGER":"半角整数ではありません。"
                    
                },
                totalPaymentAmount: {
                    "FIELD_IS_BLANK": "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                totalTaxDeductionAmount :{
                    "FIELD_IS_BLANK": "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "半角整数の10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                withholdingTaxAmountPayment: {
                    "FIELD_IS_BLANK": "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                serviceFee: {
                    "FIELD_IS_BLANK": "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "半角整数の10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                transferFee: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "半角整数の10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                paymentConsumptionTax: {
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "半角整数の10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                withholdingTaxAmountSettlement: {
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "半角整数の10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                transactionBank: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "30桁を超えています。"
                },
                transactionBranch : {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "30桁を超えています。"
                },
                depositItem: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "30桁を超えています。"
                },
                accountNumber: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "7桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。 "
                },
                accountName: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "50桁を超えています。"
                },
                sumCCServiceUsageFee:{
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    "FIELD_IS_NOT_INTEGER":"半角整数ではありません。",
                    "FIELD_HAS_WRONG_REQUIRED_LENGTH": "半角整数の10桁を超えています。"
                },
                depositCategory:{
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH:"30桁を超えています。"
                },
                   paymentId:{
                     "FIELD_IS_BLANK": "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
                  paymentAmount: {
                    FIELD_IS_BLANK: "必須フィールドの値が空になっています。",
                    FIELD_HAS_WRONG_REQUIRED_LENGTH: "10桁を超えています。",
                    FIELD_IS_NOT_INTEGER: "半角整数ではありません。"
                },
            }

            ctrl.searchValue = {
                cname: false,
                ckana: false,
                caddr: false,
                agent: false,
                value: null
            };

            ctrl.sortColumn = "";
            ctrl.sortOrder = "";

            ctrl.load = function () {
                adminPaymentStatementProductionMonthResource.getPage({
                    number: ctrl.page.number > 0 ? ctrl.page.number  - 1 : 0 ,
                    size: ctrl.page.size,
                    searchName: ctrl.search.checkProdCode,
                    searchAgencyCode: ctrl.search.checkAgencyCode,
                    keyword: ctrl.search.searchKey ? ctrl.search.searchKey.trim() : "",
                    sort: ctrl.sortColumn,
                    order: ctrl.sortOrder
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            ctrl.search = function () {
                ctrl.page.number = 1;
                ctrl.load();
            };
            ctrl.log = function (){
                console.log(ctrl.page)
            }

            ctrl.sort = function (value) {
                ctrl.sortOrder = ctrl.sortColumn === value && ctrl.sortOrder === "ASC" ? "DESC" : "ASC";
                ctrl.sortColumn = value;
                ctrl.page.number = 1;

                ctrl.load();
            };
                ctrl.getMessageErrorLine = function (errorList) {
                const errorMessage = Object.keys(errorList).map((key) => {
                    console.log(errorList, key, ctrl.errLineEnumColName[key],ctrl.errLineEnumCSVID[key][errorList[key]]);
                    if(errorList[key] && ctrl.errLineEnumColName[key] && ctrl.errLineEnumCSVID[key][errorList[key]]) {
                        return { key: ctrl.errLineEnumColName[key], message: ctrl.errLineEnumCSVID[key][errorList[key]] };
                    }
                    return { key, message: "" };
                });
                return errorMessage;
            }
                  ctrl.getMessageErrorLineMonth = function (errorList) {
                const errorMessage = Object.keys(errorList).map((key) => {
                    if(errorList[key] && ctrl.errLineEnumColNameMonth[key] && ctrl.errLineEnum[key][errorList[key]]) {
                        return {key: ctrl.errLineEnumColNameMonth[key], message: ctrl.errLineEnum[key][errorList[key]] };
                    }
                        return { key, message: "" };
                    });
                return errorMessage;
            }
            // watch
            $scope.$watch('ctrl.registerCsv', function (data) {
                ctrl.csvFileType = false;
                ctrl.csvValidateResult = 0;
                if (data != null) {
                    ctrl.csvName = data.name;
                    if (getExtension(data.name).toLowerCase() === "csv") {
                        ctrl.csvValidateResult = true;
                        ctrl.uploadingPaymentStatement = true;
                    } else {
                        ctrl.csvFileType = true;
                    }
                }
            });

            $scope.$watch('ctrl.registerCsvNew', function (data) {
                ctrl.csvFileTypeNew = false;
                ctrl.csvValidateResult = 0;
                if (data != null) {
                    ctrl.csvNameNew = data.name;
                    if (getExtension(data.name).toLowerCase() === "csv") {
                        ctrl.csvValidateResult = true;
                        ctrl.uploadingPaymentStatementNew = true;
                    } else {
                        ctrl.csvFileTypeNew = true;
                    }
                }
            });
            // watch
            $scope.$watch('ctrl.registerMonthCsv', function (data) {
                ctrl.csvMonthFileType = false;
                ctrl.csvMonthValidateResult = 0;
                if (data != null) {
                    ctrl.csvMonthName = data.name;
                    if (getExtension(data.name).toLowerCase() === "csv") {
                        ctrl.csvMonthValidateResult = true;
                        ctrl.uploadingPaymentStatementMonth = true;
                    } else {
                        ctrl.csvMonthFileType = true;
                    }
                }
            });

            $scope.$watch('ctrl.registerMonthCsvNew', function (data) {
                ctrl.csvMonthFileTypeNew = false;
                ctrl.csvMonthValidateResult = 0;
                if (data != null) {
                    ctrl.csvMonthNameNew = data.name;
                    if (getExtension(data.name).toLowerCase() === "csv") {
                        ctrl.csvMonthValidateResult = true;
                        ctrl.uploadingPaymentStatementMonthNew = true;
                    } else {
                        ctrl.csvMonthFileTypeNew = true;
                    }
                }
            });

            // upload csv
            ctrl.uploadCsv = function () {
                adminPaymentStatementProductionResource.uploadCsv({csv: ctrl.registerCsv}, function (data) {
                    if (data.result === 0) {
                        bootstrapModal.alert('キャスト用支払明細書 CSV の登録が成功しました。').result.then(function () {
                            ctrl.registerCsv = null;
                            ctrl.csvFileType = false;
                            ctrl.csvFileTypeNewError = "";
                            ctrl.csvValidateResult = 0;
                            ctrl.csvName = null;
                            angular.element(document.getElementById('registerCsv')).val(null);
                            $window.location.reload();
                        });
                    } else {
                        if(data.totalFailedLine) {
                            console.log(data.totalFailedLine)
                            const detailError = data?.detailLineErrorList.map(({ lineNumber, errorList }) => {
                                const errorMessage = ctrl.getMessageErrorLine(errorList);
                                    return {
                                        lineNumber,
                                        errorMessage,
                                    }
                                });
                            bootstrapModal.importLess10RowError('登録しました。', '以下の行に無効なデータが含まれています。', detailError, data.totalSuccessfulLine, data.totalFailedLine, data.totalLineImported);
                        } else {
                            bootstrapModal.alert(`登録したレコード総件数：${data.totalSuccessfulLine}件`,'プロダクション支払明細書 CSV の登録が成功しました。',true).result.then(function () {
                                $window.location.reload();
                            });
                        }
                    }
                }, function (err) {
                        if(err.data) {
                        const errorCode = err.data.errorCode;
                        const errorLine = err.data.message;
                        if (errorCode && ctrl.errCommonEnum?.[errorCode] ) {
                            ctrl.csvFileTypeNewError = errorCode === 'NUMBER_OF_DATA_FIELDS_DOES_NOT_MATCH_NUMBER_OF_HEADERS' ? ctrl.errCommonEnum?.[errorCode].replace('〇〇', errorLine) : ctrl.errCommonEnum?.[errorCode];
                        }
                    }
                });
            };

            // upload payment month statement csv
            ctrl.uploadMonthCsv = function () {
                adminPaymentStatementProductionMonthResource.uploadPaymentMonthCsv({csv: ctrl.registerMonthCsv}, function(data) {
                         if (data.result === 0) {
                        bootstrapModal.alert('キャスト用支払明細書(月) CSV の登録が成功しました。').result.then(function () {
                            ctrl.registerMonthCsvNew = null;
                            ctrl.csvMonthFileTypeNew = false;
                            ctrl.csvMonthValidateResult = 0;
                            ctrl.csvFileTypeNewErrorMonth = ""

                            ctrl.csvMonthName = null;
                            angular.element(document.getElementById('monthCsvNew')).val(null);
                            $window.location.reload();
                        });
                    } else {
                        if(data.totalFailedLine) {
                            const detailError = data?.detailLineErrorList.map(({ lineNumber, errorList }) => {
                                const errorMessage = ctrl.getMessageErrorLineMonth(errorList);
                                    return {
                                        lineNumber,
                                        errorMessage,
                                        }
                                    });
                            bootstrapModal.importLess10RowError('登録しました。', '以下の行に無効なデータが含まれています。', detailError, data.totalSuccessfulLine, data.totalFailedLine, data.totalLineImported);
                        } else {
                            bootstrapModal.alert(`登録したレコード総件数：${data.totalSuccessfulLine}件`,'プロダクション支払明細書 CSV の登録が成功しました。',true).result.then(function () {
                                $window.location.reload();
                            });
                        }
                    }
                }, function (err) {
                      const errorCode = err.data.errorCode;
                        const errorLine = err.data.message;
                    if (errorCode && ctrl.errCommonEnum?.[errorCode]) {
                         ctrl.csvFileTypeNewErrorMonth = errorCode === 'NUMBER_OF_DATA_FIELDS_DOES_NOT_MATCH_NUMBER_OF_HEADERS' ? ctrl.errCommonEnum?.[errorCode].replace('〇〇', errorLine) : ctrl.errCommonEnum?.[errorCode];
                    }
                });
            };
            ctrl.cancelUpload = function () {
                ctrl.uploadingPaymentStatement = false;
                ctrl.uploadingPaymentStatementNew = false;
                ctrl.registerCsv = null;
                ctrl.registerCsvNew = null;
                ctrl.csvFileType = false;
                ctrl.csvFileTypeNew = false;
                ctrl.csvFileTypeNewError = "";
                ctrl.csvFileTypeNewErrorMonth = ""
                ctrl.csvValidateResult = 0;
                ctrl.csvName = null;
                ctrl.csvNameNew = null;

                angular.element(document.getElementById('registerCsv')).val(null);

                //payment month csv
                ctrl.uploadingPaymentStatementMonth = false;
                ctrl.uploadingPaymentStatementMonthNew = false;

                ctrl.registerMonthCsv = null;
                ctrl.registerMonthCsvNew = null;
                ctrl.csvMonthFileType = false;
                ctrl.csvMonthFileTypeNew = false;
                ctrl.csvMonthValidateResult = 0;
                ctrl.csvMonthName = null;
                ctrl.csvMonthNameNew = null;

                angular.element(document.getElementById('monthCsv')).val(null);
            };

            function getExtension(fileName) {
                var ret;
                if (!fileName) {
                    return ret;
                }
                var fileTypes = fileName.split(".");
                var len = fileTypes.length;
                if (len === 0) {
                    return ret;
                }
                ret = fileTypes[len - 1];
                    return ret;
            }

            ctrl.showPaymentDetail = function (paymentStatementId) {

                window.open('/admin/organizer-payment/detail/' + paymentStatementId, '_blank').focus();
            };

            ctrl.deletePayment = function (obfuscatedPaymentId) {
                bootstrapModal.confirm('プロダクション用支払明細書(月)を削除しますか？', 'プロダクション用支払明細書(月)の削除').result.then(function() {
                    adminPaymentStatementProductionMonthResource.deletePayment({paymentMonthId: obfuscatedPaymentId},
                        function() {
                            bootstrapModal.alert('プロダクション用支払明細書(月)を削除しました', 'プロダクション用支払明細書(月)の削除').result.then(function() {
                                ctrl.load();
                            })
                        }, function(error) {
                        }
                    );

                }, function(err) {
                    //errorHandler.handle(err);
                });
            };

        }
    ]);
})();
