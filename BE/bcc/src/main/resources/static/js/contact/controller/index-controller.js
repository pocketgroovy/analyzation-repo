(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('IndexController',
        ['$scope', 'contactResource', 'contactType3Resource', '$window', 'blockUI', '$timeout', 'castCategoryGenreValue', 'contactShootingResource','recaptchaUtilService', 'bootstrapModal',
            function($scope, contactResource, contactType3Resource, $window, blockUI, $timeout, castCategoryGenreValue, contactShootingResource, recaptchaUtilService, bootstrapModal) {
                var ctrl = this;
                ctrl.contact = {};
                ctrl.label = {};
                $scope.imageSizeIsCheckBiggerThanError = false;
                $scope.imageExtensionError = false;

                /**
                 * 初期化
                 */
                ctrl.init = function(token) {
                    ctrl.castCategoryGenre = castCategoryGenreValue;
                    ctrl.contact = {};
                    ctrl.csrf = token;
                    ctrl.hasError = false;
                    ctrl.contactTypes = [
                        {id: 0, label: "---　選択してください　---"},
                        {id: 1, label: "タレントやモデルのキャスティングについて"},
                        {id: 2, label: "インフルエンサーマーケティングに関するお問い合わせ"},
                        {id: 3, label: "講演会講師のキャスティングに関するお問い合わせ"},
                        {id: 4, label: "サービスの料金や使い方などのサポートに関するお問い合わせ"},
                        {id: 5, label: "アライアンスや取材に関するお問い合わせ"},
                        {id: 6, label: "その他 お問い合わせ"},
                        {id: 7, label: "キャスティングと併せた撮影等について"},
                        {id: 8, label: "キャスティングご予算の相談について"},
                        {id: 9, label: "進行中のオファーについて"},
                        {id: 10, label: "システム不具合に関するお問い合わせ"}
                    ]
                    ctrl.castTypeList = [
                        {id: 0, label: "タレント・著名人"},
                        {id: 1, label: "インフルエンサー"}
                    ]
                    ctrl.snsList = [
                        {id: 0, label: "Instagram"},
                        {id: 1, label: "Twitter"},
                        {id: 2, label: "Tiktok"},
                        {id: 3, label: "Youtube"},
                        {id: 4, label: "その他"}
                    ]
                    ctrl.explainList = [
                        {id: 0, label: "オンライン"},
                        {id: 1, label: "電話"}
                    ]
                    ctrl.contactTypeDetailList = [
                        {id: 0, label: "クラウドキャスティングの資料が欲しい"},
                        {id: 1, label: "オンラインやお電話でのご説明希望"},
                        {id: 2, label: "その他"},
                        {id: 3, label: "オファーについて"},
                        {id: 4, label: "キャンセルについて"},
                    ]
                    ctrl.offerStatusList = [
                        {id: 0, label: "未公開"},
                        {id: 1, label: "公開中"}
                    ]
                    ctrl.paymentStatusList = [
                        {id: 0, label: "決済前"},
                        {id: 1, label: "決済後"}
                    ]
                    ctrl.membershipTypeList = [
                        {id: 0, label: "クライアント"},
                        {id: 1, label: "キャスト"},
                        {id: 2, label: "プロダクション"}
                    ]
                    ctrl.deviceUsedList = [
                        {id: 0, label: "スマートフォン"},
                        {id: 1, label: "パソコン"},
                        {id: 2, label: "どちらも利用"}
                    ]
                    //ctrl.contact.contactType = ctrl.contactTypes[0];
                    ctrl.contact.contactType = "0";
                    ctrl.contact.contactTypeDetailOption = "0";
                    ctrl.contact.explainOption = null;
                    ctrl.contact.castTypeOption = null;
                    ctrl.contact.snsOption = null;
                    ctrl.contact.offerStatusOption = null;
                    ctrl.contact.paymentStatusOption = null;
                    ctrl.contact.membershipTypeOption = null;
                    ctrl.contact.deviceUsedOption = null;
                    ctrl.confirm = false;

                    ctrl.categories = {
                        1: false,
                        2: false,
                        3: false,
                        4: false,
                        5: false,
                        6: false,
                        7: false,
                        8: false
                    };
                    $scope.isContactType1Active = false;
                    $scope.isContactType2Active = false;
                    $scope.isContactType3Active = false;
                    $scope.isContactType4Active = false;
                    $scope.isContactType5Active = false;
                    $scope.isContactType6Active = false;
                    $scope.isContactType8Active = false;
                    $scope.isContactType9Active = false;
                    $scope.isContactType10Active = false;
                    $scope.isContacttypeShootingActive = false;

                    if(localStorage.getItem("contact_appointment_cast") != null) {
                        ctrl.contact.type3 = {};
                        ctrl.contact.cast = localStorage.getItem("contact_appointment_cast");
                        ctrl.contact.type3.performer = localStorage.getItem("contact_appointment_cast");
                        localStorage.removeItem("contact_appointment_cast")
                        ctrl.contact.contactType = 1;
                    }

                }

                ctrl.desiredDatePlaceholder = "第一希望：\n第二希望：\n第三希望：\n";

                ctrl.checkContent = function (contactType, contactTypeDetailOption) {
                    if ((contactType === 4 || contactType === 9) && contactTypeDetailOption === "0") {
                        return 'none';
                    }
                    return 'block';
                }

                ctrl.checkDisplayDetail = function (contactType) {
                    if (contactType === 4 &&
                        (ctrl.contact.contactTypeDetailOption === 2 || ctrl.contact.contactTypeDetailOption === 3)) {
                        return true;
                    }
                    return contactType !== 7 && contactType !== 8 && contactType !== 4 && contactType !== 9 && contactType !== 10;
                }

                ctrl.changeContactTypeDetailOption = function () {
                    ctrl.contact.contactTypeDetailOption = "0";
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
                
                $scope.$watch('ctrl.contact.contactType', function(newValue) {
                	// 初期化
                	$scope.isContactType1Active = false;
                    $scope.isContactType2Active = false;
                    $scope.isContactType3Active = false;
                    $scope.isContactType4Active = false;
                    $scope.isContactType5Active = false;
                    $scope.isContactType6Active = false;
                    $scope.isContactType8Active = false;
                    $scope.isContactType9Active = false;
                    $scope.isContactType10Active = false;
                    $scope.isContacttypeShootingActive = false;
                    // 選択されたお問い合わせ種別のclassをactiveにする
                	if (ctrl.contact.contactType === 1) {
                        $scope.isContactType1Active = true;
                        $scope.contactCode = "talent-model";
                	}
                	if (ctrl.contact.contactType === 2) {
                		$scope.isContactType2Active = true;
                        $scope.contactCode = "influencer";
                	}
                	if (ctrl.contact.contactType === 3) {
                		$scope.isContactType3Active = true;
                        $scope.contactCode = "lecture";
                	}
                	if (ctrl.contact.contactType === 4) {
                		$scope.isContactType4Active = true;
                        $scope.contactCode = "service";
                	}
                	if (ctrl.contact.contactType === 5) {
                		$scope.isContactType5Active = true;
                        $scope.contactCode = "alliance-press";
                	}
                	if (ctrl.contact.contactType === 6) {
                		$scope.isContactType6Active = true;
                        $scope.contactCode = "other";
                    }

                    if (ctrl.contact.contactType === 7) {
                        $scope.isContacttypeShootingActive = true;
                        $scope.contactCode = "shooting"; //shooting
                    }
                    if (ctrl.contact.contactType === 8) {
                        $scope.isContactType8Active = true;
                        $scope.contactCode = "budget";
                    }
                    if (ctrl.contact.contactType === 9) {
                        $scope.isContactType9Active = true;
                        $scope.contactCode = "offer";
                    }
                    if (ctrl.contact.contactType === 10) {
                        $scope.isContactType10Active = true;
                        $scope.contactCode = "system";
                    }
                    ctrl.invalidcontactType = false;
                });

                var relatedBusinessQuestion = {1: 'スチール撮影', 2: '動画撮影・映像編集', 3: 'PRイベント', 4: 'その他'};
                var staffQuestion = {1: 'スチールカメラマン', 2: 'ムービーカメラマン', 3: 'ヘアメイク', 4: 'スタイリスト', 5: 'その他'};

                $scope.updateFileName = function(input) {
                    if (input.files[0]) {
                        $scope.imageSizeIsCheckBiggerThanError = input.files[0].size > 10485760;

                        $scope.imageExtensionError = !input.files[0].type.match(/image\/(jpeg|png)/);

                        if ($scope.imageSizeIsCheckBiggerThanError === false && $scope.imageExtensionError === false) {
                            $scope.fileName = input.files[0].name;
                            ctrl.contact.img = input.files[0];
                        } else {
                            $scope.fileName = "";
                            ctrl.contact.img = new File([], "");
                        }
                        $scope.$apply();
                    }
                };

                ctrl.removeImg = function () {
                    $scope.fileName = "";
                    ctrl.contact.img = new File([], "");
                    $scope.$apply();
                }

                /**
                 * submit
                 *
                 * @param form
                 * @returns {boolean}
                 */

                ctrl.click = async function (){
                    recaptchaUtilService.executeRecaptcha(function (connect) {
                        if (connect) {
                            ctrl.upload();
                        } else {
                            bootstrapModal.recaptchaFalse('メールを送信できませんでした', 'メール送信エラー').result.then();
                        }
                    });
                }

                ctrl.submit = async function (form) {
                    ctrl.invalidcontactType = false;
                    ctrl.invalidcontactTypeChild = false;

                    if (form.$valid && ctrl.contact.contactType != 0 && $scope.imageSizeIsCheckBiggerThanError === false && $scope.imageExtensionError === false &&
                        (parseInt(ctrl.contact.contactTypeDetailOption) !== 0 || (parseInt(ctrl.contact.contactTypeDetailOption) === 0 && !ctrl.showByContactTypes([4, 9])))
                    ) {
                        ctrl.hasError = false;
                        ctrl.contact.tel = ctrl.label.tel1 + '-' + ctrl.label.tel2 + '-' + ctrl.label.tel3;
                        if (ctrl.contact.contactType == 7) {
                            ctrl.contact.typeShooting.shootingAndRelatedOption = ctrl.shootingAndRelatedOption == 1 ? 'あり' : ctrl.shootingAndRelatedOption == 0 ? 'なし' : null;
                            ctrl.contact.typeShooting.relatedBusinessQuestion = ctrl.relatedBusinessQuestion != null ? (ctrl.relatedBusinessQuestion == 4 ? (ctrl.relatedBusinessQuestionText ? ctrl.relatedBusinessQuestionText.etc : null) : relatedBusinessQuestion[ctrl.relatedBusinessQuestion]) : null;
                            ctrl.contact.typeShooting.staffQuestion = ctrl.staffQuestion != null ? (ctrl.staffQuestion == 5 ? (ctrl.staffQuestionText ? ctrl.staffQuestionText.etc : null) : staffQuestion[ctrl.staffQuestion]) : null;
                        }
                        for (var i = 0; i < ctrl.contactTypes.length; ++i) {
                            if (ctrl.contactTypes[i].id == ctrl.contact.contactType) {
                                ctrl.label.contactType = ctrl.contactTypes[i].label;
                                break;
                            }
                        }
                        ctrl.confirm = true;
                        ctrl.contact.castType = ctrl.contact.castTypeOption ? ctrl.castTypeList[ctrl.contact.castTypeOption - 1].label : null
                        ctrl.contact.contactTypeDetail = (ctrl.contact.contactTypeDetailOption && ctrl.contact.contactTypeDetailOption !== "0") ? ctrl.contactTypeDetailList[ctrl.contact.contactTypeDetailOption - 1].label : null
                        ctrl.contact.sns = ctrl.contact.snsOption ? ctrl.snsList[ctrl.contact.snsOption - 1].label : null
                        ctrl.contact.explain = ctrl.contact.explainOption ? ctrl.explainList[ctrl.contact.explainOption - 1].label : null
                        ctrl.contact.offerStatus = ctrl.contact.offerStatusOption ? ctrl.offerStatusList[ctrl.contact.offerStatusOption - 1].label : null
                        ctrl.contact.paymentStatus = ctrl.contact.paymentStatusOption ? ctrl.paymentStatusList[ctrl.contact.paymentStatusOption - 1].label : null
                        ctrl.contact.membershipType = ctrl.contact.membershipTypeOption ? ctrl.membershipTypeList[ctrl.contact.membershipTypeOption.id].label : null
                        ctrl.contact.deviceUsed = ctrl.contact.deviceUsedOption ? ctrl.deviceUsedList[ctrl.contact.deviceUsedOption.id].label : null
                        ctrl.scrollToAnchor('#confirm_position');
                    } else {
                        ctrl.hasError = true;
                        ctrl.invalidcontactType = ctrl.contact.contactType == 0;
                        ctrl.invalidcontactTypeChild = ctrl.contactTypeChildValid();
                        ctrl.scrollToAnchor('#confirm_position');
                    }

                }


                ctrl.contactTypeChildValid = function (){
                    if(!ctrl.contact.contactType){
                        return true;
                    }

                    if(ctrl.contact.contactType == 4 || ctrl.contact.contactType == 9){
                        return !ctrl.contact.contactTypeDetailOption || parseInt(ctrl.contact.contactTypeDetailOption) < 1;
                    }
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

                ctrl.redirectSendMailPage = function () {
                    if (ctrl.contact.contactType === 3) {
                        contactType3Resource.sendMail({inputData: ctrl.contact, csrf: ctrl.csrf}, function (data) {
                            blockUI.stop();
                            $window.location.href = "/contact/thanks/" + $scope.contactCode;
                        }, function (err) {
                            //errorHandler.handle(err);
                            console.log(err);
                        });
                    } else if (ctrl.contact.contactType === 7) {
                        contactShootingResource.sendMail({inputData: ctrl.contact, csrf: ctrl.csrf}, function (data) {
                            blockUI.stop();
                            $window.location.href = "/contact/thanks/" + $scope.contactCode;
                        }, function (err) {
                            //errorHandler.handle(err);
                            console.log(err);
                        });
                    } else {
                        contactResource.regist({inputData: ctrl.contact, csrf: ctrl.csrf}, function (data) {
                            blockUI.stop();
                            $window.location.href = "/contact/thanks/" + $scope.contactCode;
                        }, function (err) {
                            //errorHandler.handle(err);
                            console.log(err);
                        });
                    }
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
                ctrl.upload = function () {
                    blockUI.start();
                    if (ctrl.contact.contactType === 4 && ctrl.contact.contactTypeDetailOption === 1) {

                        var downloadFile = function (url) {
                            return new Promise(function (resolve, reject) {
                                var xhr = new XMLHttpRequest();
                                xhr.open("GET", url, true);
                                xhr.responseType = "blob";
                                xhr.onload = function () {
                                    if (xhr.status === 200) {
                                        resolve(xhr.response);
                                    } else {
                                        reject(new Error("download failed"));
                                    }
                                };
                                xhr.send();
                            });
                        };

                        downloadFile("/file/contact/『クラウドキャスティング』サービス概要資料.pdf")
                            .then(function (blob) {
                                var link = document.createElement("a");
                                link.href = window.URL.createObjectURL(blob);
                                link.download = "『クラウドキャスティング』サービス概要資料.pdf";
                                document.body.appendChild(link);
                                link.click();
                            })
                            .then(() => {
                                ctrl.redirectSendMailPage();
                            })
                            .catch(function (error) {
                                console.error(error);
                            });
                    } else {
                        ctrl.redirectSendMailPage();
                    }
                }
            }
        ]).factory('contactResource',["$resource",function($resource){
        return $resource('/contact/sendMail', {}, {
            regist: {
                method:'POST',
                transformRequest: function (data) {
                    var formData = new FormData();
                    Object.keys(data.inputData).forEach(function(key) {
                        if(data.inputData[key]){
                            formData.append(key, data.inputData[key]);
                        }
                    });
                    formData.append("_csrf", data.csrf);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
        })
    }]).factory('contactType3Resource',["$resource",function($resource){
        return $resource('/contact/sendMailType3', {}, {
            sendMail: {
                method:'POST',
                transformRequest: function (data) {
                    var formData = new FormData();
                    Object.keys(data.inputData).forEach(function(key) {
                    	let value = data.inputData[key]
                    	if (key == "type3") {
                    		Object.keys(value).forEach(function(key2) {
                    			formData.append(key2, value[key2]);
                    		})
                    	} else {
                    		formData.append(key, data.inputData[key]);
                    	}
                    });
                    formData.append("_csrf", data.csrf);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        })
            }]).factory('contactShootingResource',["$resource",function($resource){
                return $resource('/contact/sendMailShooting', {}, {
                    sendMail: {
                        method:'POST',
                        transformRequest: function (data) {
                            var formData = new FormData();
                            Object.keys(data.inputData).forEach(function(key) {
                                let value = data.inputData[key];
                                if (key == "typeShooting") {
                                    Object.keys(value).forEach(function(key2) {
                                        formData.append(key2, value[key2]);
                                    })
                                } else {
                                    formData.append(key, data.inputData[key]);
                                }
                            });
                            formData.append("_csrf", data.csrf);
                            return formData;
                        },
                        headers: { 'Content-Type': undefined }
                    }
                })
            }])
})();
