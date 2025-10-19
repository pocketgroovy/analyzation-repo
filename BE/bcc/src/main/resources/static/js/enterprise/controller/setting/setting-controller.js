(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('SettingController',
        ['$http', '$scope', '$modal', 'bootstrapModal', 'templateResource', '$window', 'productionPrefectureValue', 'enterpriseAccountResource', 'errorHandler','yubinbangoService',
            function ($http, $scope, $modal, bootstrapModal, templateResource, $window, productionPrefectureValue, enterpriseAccountResource, errorHandler, yubinbangoService) {

                let ctrl = this;
                ctrl.production = {};
                ctrl.production2 = {};
                ctrl.notification = {};
                ctrl.prefectureValue = productionPrefectureValue;
                ctrl.castFeeRatioInvalid = false;
                ctrl.bankAccount = {};
                ctrl.accountTypes = {
                    "NORMAL": "普通",
                    "TEMP": "当座"
                };
                ctrl.accountNameTypes = {
                    "PERSONAL": "個人名義",
                    "LEGAL": "法人名義"
                }

                const BANK = "銀行";
                const BRANCH = "支店";

                ctrl.init = function (message, production, notification) {
                    ctrl.production = production;
                    ctrl.production2 = production;
                    ctrl.notification = notification;
                    ctrl.isMessageToEnterpriseNotificationEnabled = !(ctrl.notification.isAgency == true && ctrl.notification.agencyAuthorityLevel == 1);
                    ctrl.production.prefectureName = ctrl.prefectureValue[ctrl.production.prefectureId - 1].value
                    if (message != null && message.length > 0) {
                        bootstrapModal.alert(message, "LINE通知設定").result.then(function () {
                        });
                    }

                    $http({
                        method: 'GET',
                        url:'/enterprise/api/organizer/bank-account',
                        data: ''
                    }).then(data => {
                        ctrl.bankAccount = data.data;
                        if (ctrl.bankAccount) {
                            ctrl.bankAccount.accountType = ctrl.accountTypes[`${ctrl?.bankAccount?.accountType}`]
                            ctrl.bankAccount.accountNameType = ctrl.accountNameTypes[`${ctrl?.bankAccount?.accountNameType}`]
                            ctrl.bankAccount.bankName = ctrl.bankAccount.bankName.includes(BANK) ? ctrl.bankAccount.bankName : ctrl.bankAccount.bankName+=BANK;
                            ctrl.bankAccount.branchName = ctrl.bankAccount.branchName.includes(BRANCH) ? ctrl.bankAccount.branchName : ctrl.bankAccount.branchName+=BRANCH;
                        }
                    })

                }

                ctrl.createTemplate = function () {
                    $modal.open({
                        templateUrl: 'modal_accountcreate_messagetemplate',
                        controller: 'TemplateCreateController as ctrl',
                        size: 'lg'
                    });
                }

                ctrl.editTemplate = function (templateId) {
                    $modal.open({
                        templateUrl: 'modal_accountedit_messagetemplate',
                        controller: 'TemplateEditController as ctrl',
                        size: 'lg',
                        resolve: {
                            templateId: function () {
                                return templateId;
                            }
                        }
                    });
                }

                ctrl.deleteTemplate = function (templateId) {
                    bootstrapModal.confirm('テンプレートを削除しますか？', 'テンプレートの削除').result.then(function () {
                        templateResource.delete({ templateId: templateId },
                            function () {
                                bootstrapModal.alert('テンプレートを削除しました', 'テンプレートの削除').result.then(function () {
                                    $window.location.reload();
                                });
                            }, function (err) {
                                errorHandler.handle(err);
                            }
                        );
                    });
                }

                ctrl.LineAuthentication = function () {
                    $window.location.pathname = "/enterprise/api/line";
                }

                ctrl.mail = function () {
                    bootstrapModal.confirm('登録情報を変更申請しますか？', '登録情報の変更申請').result.then(function () {

                        enterpriseAccountResource.request(ctrl.production,
                            function (data) {
                                bootstrapModal.alert('登録情報を変更申請しました', '登録情報の変更申請').result.then(function () {
                                    $window.location.reload();
                                });
                            }, function (err) {
                                errorHandler.handle(err);
                            }
                        );
                    });
                }

                ctrl.save = function () {
                    bootstrapModal.confirm('登録情報を変更しますか？', '登録情報の変更').result.then(function () {
                        enterpriseAccountResource.edit(ctrl.production2,
                            function (data) {
                                bootstrapModal.alert('登録情報を変更しました', '登録情報の変更').result.then(function () {
                                    $window.location.reload();
                                });
                            }, function (err) {
                                errorHandler.handle(err);
                            }
                        );
                    });
                }

                // 通知設定更新
                ctrl.updateNotification = function() {
                    bootstrapModal.confirm('通知情報を更新しますか？', '通知情報の更新').result.then(function () {
                        enterpriseAccountResource.editNotification(ctrl.notification,function (data) {
                            bootstrapModal.alert('通知情報を更新しました。','通知情報の更新').result.then(function () {
                            });
                        }, function (err) {
                            errorHandler.handle(err);
                            console.log(err);
                        });
                    });

                }

                // 値を監視
                $scope.$watch('ctrl.production2.castFeeRatio', function (castFeeRatio) {
                    if(castFeeRatio == null || castFeeRatio === "") {
                        ctrl.castFeeRatioInvalid = true;    
                    } else {
                        ctrl.castFeeRatioInvalid = 100 < castFeeRatio;
                    }
                })

                ctrl.clickDisplayCastFeeFlg = function () {
                    ctrl.production2.displayCastFeeFlg = !ctrl.production2.displayCastFeeFlg;
                }

                // Displays the retrieved address values 
                ctrl.getAddressFromzipcode = function () {
                    var addressList = Object.entries(yubin).find(e => e[0] == ctrl.zipSplit[0] + ctrl.zipSplit[1]);
                    var address1 = "";
                    var address2 = "";
                    if (addressList) {
                        // display data processing 
                        address1 += addressList[1][1] ? addressList[1][1] : "";

                        address1 += addressList[1][2] ? addressList[1][2] : "";
                        address2 += addressList[1][3] ? addressList[1][3] : "";

                        // zone location assignment 
                        ctrl.production.prefectureName = yubinbangoService.area[addressList[1][0]];
                    }
                    ctrl.production.address1 = address1;
                    ctrl.production.address2 = address2;
                }

                // Get file address and assign data
                ctrl.getYubinbango = function () {
                    var re = new RegExp("\\d{3}-\\d{4}$");
                    if (re.test(ctrl.production.zip)) {
                        ctrl.zipSplit = ctrl.production.zip.split('-');
                        if (ctrl.zipSplit[0]) {
                            yubinbangoService.addScriptyYubinbango(ctrl.zipSplit[0]);
                        }
                    }

                }

                if (ctrl.production.zip){
                    ctrl.getYubinbango();
                }

                ctrl.contact = function () {
                    $window.location.href = '/contact/';
                }
            }
        ]);
})();
