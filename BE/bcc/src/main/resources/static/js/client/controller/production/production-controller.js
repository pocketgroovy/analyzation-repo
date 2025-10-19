(function () {
    'use strict';

    // var app = angular.module('BijinApp');
    var app = angular.module('BijinAppProduction', ['BijinApp', 'blockUI']);

    app.controller('ProductionController',
        ['$scope', 'contactResource', '$window', 'blockUI', 'errorHandler', 'recaptchaUtilService', 'bootstrapModal',
            function ($scope, contactResource, $window, blockUI, errorHandler, recaptchaUtilService, bootstrapModal) {
                var ctrl = this;
                ctrl.contact = {};
                ctrl.label = {};
                ctrl.backPosition = 0;
                ctrl.submitFlg = false;

                ctrl.init = function (token, prefix) {
                    ctrl.csrf = token;
                    ctrl.contact.prefix = prefix;
                }

                ctrl.scrollToAnchor = function (id) {
                    $('body,html').animate({ scrollTop: $(id).offset().top - 40 , }, 100, 'swing');
                    ctrl.openMenu = false;
                    return false;
                }

                ctrl.submit = function (form) {

                    // back用に戻る位置を取得
                    // このタイミングで取得するのは、back()時に取得しても0になってしまうため。
                    ctrl.backPosition = $('#production-contactform').offset().top - 40;
                    ctrl.submitFlg = true;

                    if (form.$valid) {
                        ctrl.hasError = false;
                        ctrl.contact.tel = ctrl.label.tel1 + '-' + ctrl.label.tel2 + '-' + ctrl.label.tel3;
                        ctrl.confirm = true;
                        ctrl.scrollToAnchor('body');
                    } else {
                        ctrl.hasError = true;
                        ctrl.scrollToAnchor('#production-contactform');
                    }

                }

                ctrl.back = function () {
                    ctrl.confirm = false;
                    $('body,html').animate({ scrollTop: ctrl.backPosition, }, 100, 'swing');
                }

                ctrl.recaptcha = async function (){
                    recaptchaUtilService.executeRecaptcha(function (connect) {
                        if (connect) {
                            ctrl.send();
                        } else {
                            bootstrapModal.recaptchaFalse('メールを送信できませんでした', 'メール送信エラー').result.then();
                        }
                    });
                }

                ctrl.send = function () {
                    contactResource.regist({ inputData: ctrl.contact, csrf: ctrl.csrf }, function (data) {
                        blockUI.stop();
                        $window.location.href = "/contact/thanks/" + ctrl.contact.prefix;
                    }, function (err) {
                        blockUI.stop();
                        errorHandler.handle(err);
                    });
                }

            }
        ]).factory('contactResource', ["$resource", function ($resource) {
            return $resource('/contact/production:id', { id: '@id' }, {
                regist: {
                    method: 'POST',
                    url: '/contact/production',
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
