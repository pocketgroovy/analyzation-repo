(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AgencyRegisterController',
        ['$scope', '$modalInstance', 'agencyResource', 'agencyType', 'errorHandler', '$timeout', 'bootstrapModal', 'agency', '$q', '$window', '$modal', 'createCastListFlgValue', 'displayCastPanelFlgValue', 'organizerResource', 'userMemo',
        function($scope, $modalInstance, agencyResource, agencyType, errorHandler, $timeout, bootstrapModal, agency, $q, $window, $modal, createCastListFlgValue, displayCastPanelFlgValue, organizerResource, userMemo) {
            var ctrl = this;
            var emailAgency;
            var forms = $scope.forms = {};
            ctrl.radioItem2 = createCastListFlgValue;
            ctrl.radioItem3 = displayCastPanelFlgValue;

            ctrl.agencyType = agencyType;

            if (userMemo != null) {
                ctrl.userMemo = userMemo.info;
            } else {
                ctrl.userMemo = null;
            }

            //agency-list-controllerから受け渡し
            if (agency != null) {
                ctrl.agency = agency.agency;
                ctrl.role = agency.adminRole;
                emailAgency = ctrl.agency.email;
                if(ctrl.agency.castListImg == "delete"){
                	ctrl.agency.castListImg = null;
                }
                //clear cache in cloudfront when change image
                if (ctrl.agency.clientLogoImg != null){
                    ctrl.agency.clientLogoImg = ctrl.agency.clientLogoImg + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.agency.clientBackgroundImg != null){
                    ctrl.agency.clientBackgroundImg = ctrl.agency.clientBackgroundImg + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.agency.clientAboutImg1 != null){
                    ctrl.agency.clientAboutImg1 = ctrl.agency.clientAboutImg1 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.agency.clientAboutImg2 != null){
                    ctrl.agency.clientAboutImg2 = ctrl.agency.clientAboutImg2 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.agency.castListImg != null){
                    ctrl.agency.castListImg = ctrl.agency.castListImg + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.agency.castPanelImg != null){
                    ctrl.agency.castPanelImg = ctrl.agency.castPanelImg + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
            } else {
            	ctrl.agency = agency;
            }

            //productionList取得
            organizerResource.getList({}, function (data) {
                ctrl.production = data.organizers;
            },function (err) {
                errorHandler.handle(err);
                console.log(err);
            });

            ctrl.inputCastListFlg = function (value) {
                ctrl.agency.createCastListFlg = value;
            }

            ctrl.inputCastPanelFlg = function (value) {
                ctrl.agency.displayCastPanelFlg = value;
            }
            
          //ラジオボタン用チェックを入れるべきか判定
            ctrl.isMatch = function(checkValue, key){
                return angular.equals(checkValue, key)
            }

            // 保存
            ctrl.save = function() {

					if (ctrl.agency.resetPassword == null) {
						ctrl.agency.password = null;
					} else {
						ctrl.agency.password = ctrl.agency.resetPassword;
					}
                agencyResource.edit(ctrl.agency, function (data) {
                    $window.location.reload();
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }
            // 保存
            ctrl.register = function() {

            	if(ctrl.agency.resetPassword != null){
            		ctrl.agency.password = ctrl.agency.resetPassword;
            	}
                agencyResource.save(ctrl.agency, function (data) {
                    $window.location.reload();
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            // 削除
            ctrl.delete = function() {
                ctrl.agency.deleteFlag = true;
                agencyResource.edit(ctrl.agency, function (data) {
                    bootstrapModal.alert('代理店を削除しました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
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
                                userId : ctrl.agency.userId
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

            ctrl.selectClientRegistration = function (value){
                ctrl.agency.clientRegistrationScreenFlg = value;
                if (value !== 2) {
                    ctrl.agency.tagId = '';
                    ctrl.invalidTagId = false;
                }
            };

            var currentTagIds = ctrl.agency ? ctrl.agency.currentTagIds.map(num => num.toString()) : [];
            ctrl.ensureHalfwidth = function() {
                var tagId = ctrl.agency.tagId;
                var halfwidthValue = '';
                for (var i = 0; i < tagId.length; i++) {
                    var charCode = tagId.charCodeAt(i);
                    if (charCode < 0xFF00 || charCode > 0xFFEF) {
                        halfwidthValue += tagId.charAt(i);
                    }
                }
                if (tagId !== halfwidthValue) {
                    ctrl.agency.tagId = halfwidthValue;
                }
                ctrl.invalidTagId = currentTagIds.indexOf(tagId) === -1;
            };
            ctrl.checkEmail = function(email) {
                if (email && (emailAgency === null || email !== emailAgency)) {
                    agencyResource.validateEmail({email: email}, function (data) {
                        ctrl.emailExists = data.data;
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                } else {
                    ctrl.emailExists = false;
                }
            };

            ctrl.selectTestFlg = function (value){
                ctrl.agency.testFlg = value;
            };
        }
    ]);
})();
