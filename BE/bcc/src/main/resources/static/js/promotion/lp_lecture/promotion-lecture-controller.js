(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('PromotionLectureController',
        ['$scope', 'contactResource', '$window', '$location', '$anchorScroll', 'blockUI', 'errorHandler', 'recaptchaUtilService', 'bootstrapModal',
            function($scope, contactResource, $window, $location, $anchorScroll, blockUI, errorHandler, recaptchaUtilService, bootstrapModal) {
                var ctrl = this;
                ctrl.contact = {};
                ctrl.label = {
                    tel1 : "",
                    tel2 : "",
                    tel3 : ""
                };
                ctrl.backPosition = 0;
                ctrl.contact.prefix = "lecture";
                ctrl.contact.code = "lecture";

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
                        $location.hash("contact");
                        $anchorScroll();
                        $location.hash(old);
                    } else {
                        ctrl.hasError = true;
                    }

                }

                /**
                 * 修正する
                 */
                ctrl.back = function() {
                    ctrl.confirm = false;
                    var old = $location.hash();
                    $location.hash("contact");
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
                        $window.location.href = "/promotion/thanks/lecture";
                    }, function (err) {
                        blockUI.stop();
                        errorHandler.handle(err);
                    });
                }

            }
        ]).factory('contactResource',["$resource",function($resource){
            return $resource('/contact/promotion/lecture', {}, {
                sendMail: {
                    method: 'POST',
                    url: '/contact/promotion/lecture',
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
