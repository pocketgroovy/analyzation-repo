(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('PaymentListController', ['errorHandler', '$scope', '$modal', '$q', 'prefectureValue', 'adminPaymentRecordResource', 'bootstrapModal', '$window', 
        function(errorHandler, $scope, $modal, $q, prefectureValue, adminPaymentRecordResource, bootstrapModal, $window) {
            var ctrl = this;

            ctrl.searchValue = {
                    cname : false,
                    ckana : false,
                    caddr : false,
                    agent : false,
                    value : null
            }

            ctrl.sort = {
                    column : null,
                    value : null
            }

            ctrl.recordSelectedList = [];

            ctrl.showStatusPaymentLabel = function (status) {
                return status === 0 ? '無効' : '有効';
            }

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
            		adminPaymentRecordResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    profileCode : ctrl.search.profileCode
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            // 検索時設定
            ctrl.search = function () {
                ctrl.page.number = 1;
                ctrl.load();
            }

            // ソート時設定
            ctrl.sort = function (value) {
                ctrl.searchValue.cname = ctrl.client.cname;
                ctrl.searchValue.ckana = ctrl.client.ckana;
                ctrl.searchValue.caddr = ctrl.client.caddr;
                ctrl.searchValue.agent = ctrl.client.agent;
                ctrl.searchValue.column = ctrl.makeColumnName();
                ctrl.searchValue.value = ctrl.client.keyword;
                ctrl.sort.column = value;
                ctrl.sort.value = ctrl.sort.value == "desc" ? "asc" : "desc"
                ctrl.page.number = 1;

                ctrl.load();
            }

            // クリア時設定
            ctrl.clear = function () {
                location.reload();
            }
            
            // 調書出力
            ctrl.toReceipt = function(recordId, withMyNumber) {
            		if (withMyNumber) {
            			window.open('/admin/payment/receipt_for_admin/' + recordId, '_blank');
            		} else {
            			window.open('/admin/payment/receipt/' + recordId, '_blank');
            		}
            }

            // watch
            $scope.$watch('ctrl.registerCsv', function(data) {
                ctrl.csvFileType = false;
                ctrl.csvValidateResult = 0;
                if (data != null) {
                    ctrl.csvName = data.name;
                    if (getExtension(data.name).toLowerCase() === "csv") {
                    	ctrl.csvValidateResult = true;
                    	/*
                        updateInstagramResource.registerValidate(ctrl.registerCsv, function(data) {
                            ctrl.csvValidateResult = data.result;
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                        */
                    } else {
                        ctrl.csvFileType = true;
                    }
                }
            });
            
            // upload csv
            ctrl.uploadCsv = function(){
                adminPaymentRecordResource.uploadCsv({csv: ctrl.registerCsv}, function(data) {
                    bootstrapModal.alert('支払調書が登録されました').result.then(function () {
                        ctrl.registerCsv = null;
                        ctrl.csvFileType = false;
                        ctrl.csvValidateResult = 0;
                        ctrl.csvName =  null;
                        angular.element(document.getElementById('registerCsv')).val(null);
                        $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                });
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

            ctrl.addRecordSelected = function (id) {
                let index = ctrl.recordSelectedList.indexOf(id);
                if (index !== -1) {
                    ctrl.recordSelectedList.splice(index, 1);
                } else {
                    ctrl.recordSelectedList.push(id);
                }
            }

            ctrl.updateRecords = function (status) {
                adminPaymentRecordResource.updateStatusBatchPaymentRecords({status: status, recordSelectedList: ctrl.recordSelectedList}, function(data) {
                    ctrl.recordSelectedList = [];
                    if (ctrl.page.number === 0) {
                        ctrl.page.number++;
                    }
                    ctrl.load();
                });
            }
        }
    ]);
})();
