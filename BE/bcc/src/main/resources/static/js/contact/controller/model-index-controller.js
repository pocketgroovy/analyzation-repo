(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('modelIndexController',
        ['$scope', 'castContactResource', '$window', 'blockUI', 'recaptchaUtilService', 'bootstrapModal',
            function($scope, castContactResource, $window, blockUI, recaptchaUtilService, bootstrapModal) {
                var ctrl = this;
                ctrl.contact = {};
                ctrl.label = {};
                ctrl.contactOptions = {
                    1:"ログインIDを忘れてしまいました",
                    2:"プロフィール画像が登録出来ません",
                    3:"掲載中の【募集】オファーについて",
                    4:"【応募中】のオファーについて",
                    5:"メッセージの送信ができません",
                    6:"クライアントからの連絡が来ません",
                    7:"SNSのDMに直接オファーがきました",
                    8:"その他"
                };

                const ACCEPT_TYPES = ["png", "jpg", "jpeg", "gif"];

                /**
                 * 初期化
                 */
                ctrl.init = function(token) {
                    ctrl.contact = {};
                    ctrl.csrf = token;
                    ctrl.hasError = false;
                    ctrl.confirm = false;
                    ctrl.errorShowingRealName = false;
                    var numberOfYears = (new Date()).getYear() + 1;
                    ctrl.years = $.map($(Array(numberOfYears)), function (val, i) { return (i + 1900); });
                    ctrl.months = $.map($(Array(12)), function (val, i) { return i + 1; });
                    ctrl.days = $.map($(Array(31)), function (val, i) { return i + 1; });
                }

                ctrl.confirmDetail = function() {
                    showAllError();
                    if (validateField("realName") && validateField("nickName")
                        && validateField("birthYear") && validateField("birthMonth") && validateField("birthDate")
                        && validateField("email") && validateField("contactOption")
                        && !ctrl.nickNameError && !ctrl.realNameError
                        && !ctrl.emailTextError2 && !ctrl.emailTextError
                        && !ctrl.receivableEmailTextError2 && !ctrl.receivableEmailTextError
                        && validateImage("image1") && validateImage("image2") && validateImage("image3")
                        && validateImage("image4") && validateImage("screenShot")
                    ) {
                        ctrl.contact.image1 = getImage("image1");
                        ctrl.contact.image2 = getImage("image2");
                        ctrl.contact.image3 = getImage("image3");
                        ctrl.contact.image4 = getImage("image4");
                        ctrl.contact.screenShot = getImage("screenShot");
                        ctrl.preImage1 = ctrl.contact.image1 ? URL.createObjectURL(ctrl.contact.image1) : null;
                        ctrl.preImage2 = ctrl.contact.image2 ? URL.createObjectURL(ctrl.contact.image2) : null;
                        ctrl.preImage3 = ctrl.contact.image3 ? URL.createObjectURL(ctrl.contact.image3) : null;
                        ctrl.preImage4 = ctrl.contact.image4 ? URL.createObjectURL(ctrl.contact.image4) : null;
                        ctrl.preScreenShot = ctrl.contact.screenShot ? URL.createObjectURL(ctrl.contact.screenShot) : null;
                        ctrl.contact.birthDay = ctrl.contact.birthYear + "/" + ctrl.contact.birthMonth + "/" + ctrl.contact.birthDate;
                        ctrl.confirm = true;
                        document.body.scrollTop = 0; // For Safari
                        document.documentElement.scrollTop = 0; // For Chrome, Firefox, IE and Opera
                    } else {
                        ctrl.confirm = false;
                        document.body.scrollTop = 500; // For Safari
                        document.documentElement.scrollTop = 500; // For Chrome, Firefox, IE and Opera
                    }
                };

                function showAllError() {
                    ctrl.errorShowingRealName = true;
                    ctrl.errorShowingNickName = true;
                    ctrl.errorShowingEmail = true;
                    ctrl.errorShowingYear = true;
                    ctrl.errorShowingMonth = true;
                    ctrl.errorShowingDate = true;
                    ctrl.errorShowingContactTypes = true;
                    ctrl.errorShowingReceivableEmail = true;
                }

                function validateImage(imageId) {
                    var image = getImage(imageId);
                    if (!image) {
                        return true;
                    }
                    var fileExtension = image.name.split('.').pop().toLowerCase();
                    if (!ACCEPT_TYPES.includes(fileExtension)) {
                        return false;
                    }
                    return image.size <= 5242880;

                }

                function getImage(imageId) {
                    return document.getElementById(imageId) ? (document.getElementById(imageId).files.length > 0 ? document.getElementById(imageId).files[0] : ctrl.contact[imageId]) : (ctrl.contact[imageId] ? ctrl.contact[imageId] : null);
                }

                ctrl.loadFile = function(event, elementId, image) {
                    var output = document.getElementById(elementId);
                    image = event.target.files[0];
                    output.innerText = image.name;
                };

                ctrl.changeRealName = function() {
                    let realName = ctrl.contact.realName;
                    validateTextField(realName, "realNameError");
                };

                function validateTextField(textField, error) {
                    if (textField) {
                        ctrl[error] = checkSpecialCharacters(textField);
                    } else {
                        ctrl[error] = false;
                    }
                }

                ctrl.hideError = function(labelName) {
                    ctrl[labelName] = false;
                };

                ctrl.showError = function(labelName) {
                    ctrl[labelName] = true;
                };

                ctrl.changeNickName = function() {
                    let nickName = ctrl.contact.nickName;
                    validateTextField(nickName, "nickNameError");
                };

                ctrl.changeMail = function () {
                    var email = ctrl.contact.email;
                    checkErrorEmail(email, "emailTextError")
                };

                ctrl.changeReceivableMail = function () {
                    var receivableEmail = ctrl.contact.receivableEmail;
                    checkErrorEmail(receivableEmail, "receivableEmailTextError");
                };

                function checkErrorEmail(email, errorName) {
                    if (email) {
                        ctrl[errorName + "2"] = email.split("@").length !== 2;
                        ctrl[errorName] = validateEmailText(email);
                    } else {
                        ctrl[errorName + "2"] = false;
                        ctrl[errorName] = false;
                    }
                }

                function validateEmailText(email) {
                    return email.match(/^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$/) == null;
                }

                function checkSpecialCharacters(text) {
                    return text.match(/[^一-龠ぁ-ゔァ-ヴーa-zA-Z0-9ａ-ｚＡ-Ｚ０-９々〆〤]+$/) != null;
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
                 * 修正する
                 */
                ctrl.back = function() {
                    ctrl.confirm = false;
                    ctrl.scrollToAnchor('#confirm_position');
                }

                ctrl.showByContactTypes = function (contactTypes) {
                    return contactTypes.includes(ctrl.contact.contactType);
                };

                function validateField(fieldName){
                    return !(ctrl.contact[fieldName] == null || ctrl.contact[fieldName] == '');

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
                    	castContactResource.sendMailSupport({contact: ctrl.contact, csrf: ctrl.csrf}, function(data) {
                            blockUI.stop();
                            $window.location.href = "/cast/support/thanks/";
                        }, function (err) {
                            //errorHandler.handle(err);
                            console.log(err);
                        });
                }

            }
        ]).factory('castContactResource',["$resource",function($resource){
        return $resource('/cast/support/mail', {}, {
            sendMailSupport: {
                method:'POST',
                transformRequest: function (data) {
                    var formData = new FormData();
                    var editData = angular.copy(data.contact);
                    ["image1", "image2", "image3", "image4", "screenShot"].forEach(function (imageName) {
                        if (data.contact[imageName]) {
                            var fileName = imageName + "." + data.contact[imageName].name.split('.').pop();
                            formData.append("files", data.contact[imageName], fileName);
                        }
                        delete editData[imageName];
                    });
                    formData.append("form", new Blob([angular.toJson(editData)], {type: "application/json"}));
                    formData.append("_csrf", data.csrf);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        })
        }])
})();
