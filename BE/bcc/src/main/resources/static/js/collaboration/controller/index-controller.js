(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CollaborationController',
        ['$scope', 'contactResource', '$window', 'blockUI', '$timeout', 'castCategoryGenreValue', 'errorHandler', 'recaptchaUtilService', 'bootstrapModal',
            function($scope, contactResource, $window, blockUI, $timeout, castCategoryGenreValue, errorHandler, recaptchaUtilService, bootstrapModal) {
                var ctrl = this;
                ctrl.contact = {};
                ctrl.label = {};
                ctrl.backPosition = 0;

                /**
                 * 各コラボレーションのprefixを取得
                 *
                 * @param prefix
                 */
                ctrl.init = function(token, prefix, code) {
                    ctrl.csrf = token;
                    ctrl.contact.prefix = prefix;
                    ctrl.contact.code = code;
                }

                /**
                 * 検索
                 */
                ctrl.search = function() {
                    var path = "/client/home/search";

                    //キーワード検索フォームに値が入力されているか判定
                    if (ctrl.keyword != "" && ctrl.keyword !== void 0) {
                        path = path + "?keyword=" + ctrl.keyword;
                    }

                    $window.location.href = path;
                }

                /**
                 * アンカーリンク時の挙動
                 * @param id
                 * @returns {boolean}
                 */
                ctrl.scrollToAnchor = function(id) {
                    $('body,html').animate({scrollTop: $(id).offset().top - 40,},100,'swing');
                    ctrl.openMenu = false;
                    return false;
                }

                /**
                 * submit
                 *
                 * @param form
                 * @returns {boolean}
                 */
                ctrl.submit = function(form) {

                    // back用に戻る位置を取得
                    // このタイミングで取得するのは、back()時に取得しても0になってしまうため。
                    ctrl.backPosition = $('#alliance-contactform').offset().top - 40;

                    if (form.$valid) {
                        ctrl.hasError = false;
                        ctrl.contact.tel = ctrl.label.tel1 + '-' + ctrl.label.tel2 + '-' + ctrl.label.tel3;
                        ctrl.confirm = true;
                        ctrl.scrollToAnchor('body');
                    } else {
                        ctrl.hasError = true;
                        ctrl.scrollToAnchor('#alliance-contactform');
                    }

                }

                /**
                 * 修正する
                 */
                ctrl.back = function() {
                    ctrl.confirm = false;
                    $('body,html').animate({scrollTop: ctrl.backPosition,},100,'swing');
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
                    contactResource.regist({inputData: ctrl.contact, csrf: ctrl.csrf}, function(data) {
                        blockUI.stop();
                        $window.location.href = "/collaboration/thanks/" + ctrl.contact.code;
                    }, function (err) {
                        blockUI.stop();
                        errorHandler.handle(err);
                    });
                }

            }
        ]).factory('contactResource',["$resource",function($resource){
        return $resource('/contact/collaboration:id', { id:'@id' }, {
            regist: {
                method:'POST',
                url:'/contact/collaboration',
                transformRequest: function (data) {
                    var formData = new FormData();
                    Object.keys(data.inputData).forEach(function(key) {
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
