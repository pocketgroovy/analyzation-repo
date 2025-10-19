(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('IndexController',
        ['$scope', 'contactResource', '$window', 'blockUI', '$timeout', 'castCategoryGenreValue',
            function($scope, contactResource, $window, blockUI, $timeout, castCategoryGenreValue) {
                var ctrl = this;
                ctrl.contact = {};
                ctrl.label = {};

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
                        {id: 1, label: "自社導入"},
                        {id: 2, label: "代理店としてクライアントへ提案"}
                    ]
                    ctrl.contact.contactType = "0";
                    ctrl.confirm = false;

                    ctrl.categories = {
                        1: false,
                        2: false,
                    };
                    $scope.isContactType1Active = false;
                    $scope.isContactType2Active = false;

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
                
                $scope.$watch('ctrl.contact.contactType', function() {
                	// 初期化
                	$scope.isContactType1Active = false;
                    $scope.isContactType2Active = false;
                    // 選択されたお問い合わせ種別のclassをactiveにする
                	if (ctrl.contact.contactType === 1) {
                        $scope.isContactType1Active = true;
                	}
                	if (ctrl.contact.contactType === 2) {
                		$scope.isContactType2Active = true;
                	}
                    ctrl.invalidcontactType = false;
                });
 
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

                /**
                 * メール送信
                 */
                ctrl.upload = function() {
                    blockUI.start();
                	contactResource.regist({inputData: ctrl.contact, csrf: ctrl.csrf}, function(data) {
                        blockUI.stop();
                        $window.location.href = "/photocasting/thanks/";
                    }, function (err) {
                        //errorHandler.handle(err);
                        console.log(err);
                    });	
                    	
                }

            }
        ]).factory('contactResource',["$resource",function($resource){
        return $resource('/photocasting/sendMail', {}, {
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
