(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('TiktokController',
        ['$scope', 'contactResource', '$window', '$location', '$anchorScroll', 'blockUI', 'errorHandler','recaptchaUtilService', '$modal', 'bootstrapModal',
            function($scope, contactResource, $window, $location, $anchorScroll, blockUI, errorHandler, recaptchaUtilService, $modal, bootstrapModal) {
                var ctrl = this;
                ctrl.confirm = false;
                ctrl.contact = {};
                ctrl.label = {
                    tel1 : "",
                    tel2 : "",
                    tel3 : ""
                };
                ctrl.backPosition = 0;

                /**
                 * 各プロモーションのprefixを取得
                 *
                 * @param prefix
                 */
                ctrl.init = function(token) {
                    ctrl.csrf = token;
                }
                
                /**
                 * submit
                 *
                 * @param form
                 * @returns {boolean}
                 */
                ctrl.submit = function(form) {

                    if (form.$valid) {
                        ctrl.hasError = false;
                        ctrl.contact.tel = ctrl.label.tel1 + '-' + ctrl.label.tel2 + '-' + ctrl.label.tel3;
                        ctrl.confirm = true;
                        var old = $location.hash();
                        $location.hash("tiktok-contact");
                        $anchorScroll();
                        $location.hash(old);
                    } else {
                        ctrl.hasError = true;
                        var old = $location.hash();
                        $location.hash("tiktok-contact");
                        $anchorScroll();
                        $location.hash(old);
                    }

                }

                /**
                 * 修正する
                 */
                ctrl.back = function() {
                    ctrl.confirm = false;
                    var old = $location.hash();
                    $location.hash("tiktok-contact");
                    $anchorScroll();
                    $location.hash(old);
                }

                ctrl.recaptcha = async function (){
                    recaptchaUtilService.executeRecaptcha(function (connect) {
                        if (connect) {
                            ctrl.upload();
                        } else {
                            bootstrapModal.recaptchaFalse('メールを送信できませんでした', 'メール送信エラー').result.then();
                        }
                    });
                }


                /**
                 * メール送信
                 */
                ctrl.upload = function() {
                    blockUI.start();
                    contactResource.sendMail({inputData: ctrl.contact, csrf: ctrl.csrf}, function(data) {
                        blockUI.stop();
                        $window.location.href = "/promotion/thanks/tiktokcreator";
                    }, function (err) {
                        blockUI.stop();
                        errorHandler.handle(err);
                    });
                }

            }
        ]).factory('contactResource',["$resource",function($resource){
            return $resource('/contact/promotion/tiktokcreator', {}, {
                sendMail: {
                    method: 'POST',
                    url: '/contact/promotion/tiktokcreator',
                    transformRequest: function (data) {
                        var formData = new FormData();
                        Object.keys(data.inputData).forEach(function (key) {
                            formData.append(key, data.inputData[key]);
                        });
                        formData.append("_csrf", data.csrf);
                        return formData;
                    },
                    headers: { 'Content-Type': undefined }
                }
            })
    }])
})();
