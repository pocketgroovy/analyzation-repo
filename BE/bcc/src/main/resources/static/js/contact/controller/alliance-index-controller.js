(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AllianceIndexController',
        ['$scope', 'allianceContactResource', '$window', 'blockUI', '$timeout', 'castCategoryGenreValue', 'recaptchaUtilService', 'bootstrapModal',
            function($scope, allianceContactResource, $window, blockUI, $timeout, castCategoryGenreValue, recaptchaUtilService, bootstrapModal) {
                var ctrl = this;
                ctrl.contact = {};
                ctrl.label = {};

                /**
                 * 初期化
                 */
                ctrl.init = function(token,allianceCustom,subdomain) {
                    ctrl.castCategoryGenre = castCategoryGenreValue;
                    ctrl.contact = {
                        subdomain : subdomain ?? "",
                    };
                    if(allianceCustom != null){
                        ctrl.allianceCustom = allianceCustom;   
                        ctrl.contact.contactDestinationName = allianceCustom.contactDestinationName;
                        ctrl.contact.contactDestinationEmail = allianceCustom.contactDestinationEmail;
                    }
                    ctrl.csrf = token;
                    ctrl.hasError = false;
                    ctrl.contactTypes = [
                        {id: 1, label: "登録について"},
                        {id: 2, label: "サービスの使い方"},
                        {id: 3, label: "その他 お問い合わせ"}
                    ]
                    
                    ctrl.contact.contactType = "0";
                    ctrl.confirm = false;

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
                	ctrl.invalidcontactType = false;
                    if (form.$valid && ctrl.contact.contactType != 0) {
                        ctrl.hasError = false;
                        ctrl.contact.tel = ctrl.label.tel1 + '-' + ctrl.label.tel2 + '-' + ctrl.label.tel3;
                        for (var i = 0; i < ctrl.contactTypes.length; ++i) {
                            if (ctrl.contactTypes[i].id == ctrl.contact.contactType) {
                                ctrl.label.contactType = ctrl.contactTypes[i].label;
                                break;
                            }
                        }
                        ctrl.confirm = true;
                        ctrl.scrollToAnchor('#confirm_position');
                    } else {
                        ctrl.hasError = true;
                        ctrl.invalidcontactType = ctrl.contact.contactType == 0;
                        ctrl.scrollToAnchor('#confirm_position');
                    }

                }

                /**
                 * 修正する
                 */
                ctrl.back = function() {
                    ctrl.confirm = false;
                    ctrl.scrollToAnchor('#confirm_position');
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
                    allianceContactResource.regist({inputData: ctrl.contact, csrf: ctrl.csrf}, function(data) {
                        blockUI.stop();
                        $window.location.href = "/contact/thanks/" + ctrl.contact.subdomain;
                    }, function (err) {
                        console.log(err);
                    });	
                }

            }
        ]).factory('allianceContactResource',["$resource",function($resource){
        return $resource('/contact/sendMailForAlliance', {}, {
            regist: {
                method:'POST',
                transformRequest: function (data) {
                    var formData = new FormData();
                    Object.keys(data.inputData).forEach(function(key) {
                    	formData.append(key, data.inputData[key]);
                    });
                    formData.append("_csrf", data.csrf);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
        })
    }])
})();
