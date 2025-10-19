(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AllianceEditController',
        ['$scope', '$modalInstance', 'allianceResource', 'errorHandler', '$timeout', 'bootstrapModal', '$q', '$window', '$modal', '$rootScope', 'allianceCustom','allianceBillingFlgValue','allianceIdentificationCodeFlgValue',
            function ($scope, $modalInstance, allianceResource, errorHandler, $timeout, bootstrapModal, $q, $window, $modal, $rootScope, allianceCustom,allianceBillingFlgValue,allianceIdentificationCodeFlgValue) {
                var ctrl = this;
                ctrl.allianceCustom = allianceCustom;
                // 設定がない場合の初期値
                if(ctrl.allianceCustom.billingType == null) ctrl.allianceCustom.billingType = 0;
                if(ctrl.allianceCustom.identificationCodeFlg == null) ctrl.allianceCustom.identificationCodeFlg = 1;

                //clear cache in cloudfront when change image
                if (!ctrl.allianceCustom.ogImage || ctrl.allianceCustom.ogImage === "delete") {
                    ctrl.allianceCustom.ogImage = null;
                }
                if (!ctrl.allianceCustom.favicon || ctrl.allianceCustom.favicon === "delete") {
                    ctrl.allianceCustom.favicon = null;
                }
                if (ctrl.allianceCustom.ogImage != null) {
                    ctrl.allianceCustom.ogImage = ctrl.allianceCustom.ogImage +  "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.allianceCustom.favicon != null) {
                    ctrl.allianceCustom.favicon = ctrl.allianceCustom.favicon +  "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.allianceCustom.logoImg != null) {
                    ctrl.allianceCustom.logoImg = ctrl.allianceCustom.logoImg +  "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.allianceCustom.loginHeaderBackgroundImg != null) {
                    ctrl.allianceCustom.loginHeaderBackgroundImg = ctrl.allianceCustom.loginHeaderBackgroundImg +  "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.allianceCustom.loginHeaderImg != null) {
                    ctrl.allianceCustom.loginHeaderImg = ctrl.allianceCustom.loginHeaderImg +  "?v=" + Math.floor((Math.random() * 100) + 1);
                }

                ctrl.radioItem1 = allianceBillingFlgValue;
                ctrl.radioItem2 = allianceIdentificationCodeFlgValue
                allianceResource.getShowCastFlgOption({},
                    function (data) {
                        ctrl.radioItem3 = data.showCastFlg;
                    })
                //ラジオボタン用チェックを入れるべきか判定
                ctrl.isMatch = function (checkValue, key) {
                    return angular.equals(checkValue, key)
                }
                ctrl.inputBillingType = function (value) {
                    ctrl.allianceCustom.billingType = value;
                }
                ctrl.inputIdentificationCodeFlg = function (value) {
                    ctrl.allianceCustom.identificationCodeFlg = value;
                }
                ctrl.inputShowCastFlg = function (value) {
                    ctrl.allianceCustom.showCastFlg = value;
                }
                /**
                 * 保存
                 */
                ctrl.save = function (id) {
                    allianceResource.existsTagId({genreTag: ctrl.allianceCustom.genreTag, recommendTag: ctrl.allianceCustom.recommendTag}, function (data) {
                        if(data.genreTagResult && data.recommendTagResult){
                            allianceResource.edit({ edit:ctrl.allianceCustom , id:id}, function (data) {
                                bootstrapModal.alert('アライアンスが保存されました').result.then(function () {
                                    $modalInstance.dismiss();
                                });
                            }, function (err) {
                                errorHandler.handle(err);
                                console.log(err);
                            });
                        }else if(data.genreTagResult == false){
                            bootstrapModal.alert('「関連タグ(カンマ区切り)」項目に「登録されていないタグID」が含まれている可能性があります。').result.then();
                        }else{
                            bootstrapModal.alert('「関連タグ(おすすめ)」項目に「登録されていないタグID」が含まれている可能性があります。').result.then();
                        }
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                }

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
            }
        ])
})();
