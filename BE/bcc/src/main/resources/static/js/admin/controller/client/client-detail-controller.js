(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientDetailController',
        ['$modalInstance', 'bootstrapModal', 'client', 'userMemo', 'materialInIndustryValue', 'industryGroupValue', '$modal', 'prefectureValue', 'clientDeleteResource', '$window', 'userMemoResource',
        function($modalInstance, bootstrapModal, client, userMemo, materialInIndustryValue, industryGroupValue, $modal, prefectureValue, clientDeleteResource, $window) {
            var ctrl = this;

            //client-list-controllerから受け渡し
            ctrl.client = client.client;
            ctrl.agency = client.agency;
            ctrl.role = client.adminRole;
            ctrl.userMemo = userMemo.info;
            ctrl.industryGroupValue = industryGroupValue;
            ctrl.materialInIndustryValue = materialInIndustryValue;
            //clear cache in cloudfront when change image
            if (ctrl.client != null) {
                if (ctrl.client.identification1 != null) {
                    ctrl.client.identification1 = ctrl.client.identification1 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.client.identification2 != null) {
                    ctrl.client.identification2 = ctrl.client.identification2 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.client.identification3 != null) {
                    ctrl.client.identification3 = ctrl.client.identification3 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.client.identification4 != null) {
                    ctrl.client.identification4 = ctrl.client.identification4 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.client.industryGroup && ctrl.client.industryType) {
                    ctrl.industryType = ctrl.industryGroupValue[ctrl.client.industryGroup - 1].hasIndustryType.filter(e => e.id === ctrl.client.industryType)[0].name;
                    ctrl.industryGroup = ctrl.industryGroupValue[ctrl.client.industryGroup - 1].industryGroupName;
                }
                if (ctrl.client.materialInIndustry) {
                    ctrl.materialInIndustry = ctrl.materialInIndustryValue[ctrl.client.materialInIndustry - 1].value;
                }
            }

            // js/admin/value/配下のJSから取得
            ctrl.prefecture = prefectureValue;
            var paymentMap = {
                "1-1": "カード決済",
                "0-2": "請求書決済",
                "0-0": "請求対象外"
            };
            var paymentKey = ctrl.client.accountType + "-" + ctrl.client.paymentType;
            ctrl.paymentMethod = paymentMap[paymentKey] || "";

            ctrl.accountType = {
                0: "その他",
                1: "従量",
                2: "定額"
            }
            ctrl.paymentType = {
                0: "その他",
                1: "カード決済",
                2: "手動"
            }

            // 編集
            ctrl.edit = function() {
                $modalInstance.dismiss();
                $modal.open({
                    templateUrl: 'client_edit_modal',
                    controller: 'ClientRegisterController as ctrl',
                    size: 'lg',
                    resolve: {
                        client : function () {
                            return {
                                client : angular.copy(ctrl.client),
                                agency : ctrl.agency
                            }
                        }
                    }
                });
            };

            ctrl.openMemoModal = function () {
                $modal.open({
                    templateUrl: 'user_memo_modal',
                    controller: 'UserMemoModalController as ctrl',
                    size: 'lg',
                    resolve: {
                        userId : function () {
                            return {
                                userId : ctrl.client.id
                            }
                        },
                        userMemo: function () {
                            return {
                                info : angular.copy(ctrl.userMemo)
                            }
                        }
                    }
                });
            }
            
            //クライアント削除
            ctrl.clientDelete = function(clientId) {
            	clientDeleteResource.clientDelete({id: clientId}, function (data) {
                    bootstrapModal.alert('クライアントを削除しました').result.then(function () {
                            $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            ctrl.editCastFavorite = function() {
                $modal.open({
                    templateUrl: 'client_cast_favorite',
                    controller: 'ClientCastConfirmController as ctrl',
                    size: 'lg',
                    resolve: {
                        client : function () {
                            return {
                                client : angular.copy(ctrl.client),
                                agency : ctrl.agency
                            }
                        }
                    }
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();