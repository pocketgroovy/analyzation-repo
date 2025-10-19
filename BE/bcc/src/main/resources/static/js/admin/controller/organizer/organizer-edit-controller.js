(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('OrganizerEditController',
        ['$scope', '$modalInstance', 'organizerResource', 'errorHandler', '$timeout', 'bootstrapModal', 'organizer', '$q', '$window', '$modal', 'prefectureValue', 'publicationStatus', 'displayCastFeeFlgValue', 'createCastListFlgValue','userMemo',
        function($scope, $modalInstance, organizerResource, errorHandler, $timeout, bootstrapModal, organizer, $q, $window, $modal, prefectureValue, publicationStatus, displayCastFeeFlgValue, createCastListFlgValue, userMemo) {
            var ctrl = this;
            //organizer-list-controllerから受け渡し
            ctrl.organizer = organizer.organizer;
            ctrl.role = organizer.adminRole;
            ctrl.userMemo = userMemo.info;

            var emailOrganizer = ctrl.organizer.email;
            //clear cache in cloudfront when change image
            if (ctrl.organizer != null && ctrl.organizer.castListImg != null) {
                ctrl.organizer.castListImg = ctrl.organizer.castListImg + "?v=" + Math.floor((Math.random() * 100) + 1);
            }
            
            if(ctrl.organizer.castListImg == "delete"){
            	ctrl.organizer.castListImg = null;
            }

            // 都道府県の一覧データを取得
            ctrl.prefectureValue = prefectureValue;
            ctrl.role = organizer.adminRole;


            ctrl.inputDisplayFlg = function (value) {
                ctrl.organizer.displayCastFeeFlg = value;
            }

            ctrl.inputCastListFlg = function (value) {
                ctrl.organizer.createCastListFlg = value;
            }
            
          //ラジオボタン用チェックを入れるべきか判定
            ctrl.isMatch = function(checkValue, key){
                return angular.equals(checkValue, key)
            }

            // 保存
            ctrl.save = function() {
            	delete ctrl.organizer.loginPasswordConfirm;
            	if(ctrl.organizer.loginPassword){
            		ctrl.organizer.password = ctrl.organizer.loginPassword;
                    delete ctrl.organizer.loginPassword;
                }else{
                    delete ctrl.organizer.password;
                }
            	if(ctrl.paramCheck == 'ng'){
                    delete ctrl.organizer.email;
                }


                organizerResource.edit(ctrl.organizer, function (data) {
                    bootstrapModal.alert('オーガナイザーが保存されました').result.then(function () {
                        ctrl.organizer.castListImg = 'castListImg.' + ctrl.organizer.castListImg[0].name.split('.').pop();
                        ctrl.dismiss();
                        $modal.open({
                            templateUrl: 'organizer_detail_modal',
                            controller: 'OrganizerDetailController as ctrl',
                            size: 'lg',
                            backdrop: 'static',
                            resolve: {
                                organizer : function () {
                                    return {
                                        organizer : angular.copy(ctrl.organizer),
                                        adminRole : ctrl.role,
                                        castListImg: angular.copy(ctrl.organizer.castListImg)
                                    };
                                },
                                userMemo: function ()   {
                                    return {
                                        info : angular.copy(ctrl.userMemo)
                                    };
                                }

                            }
                        }).result.finally(function() {
                           $window.location.reload();
                        });

                    });

                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }
            
            ctrl.radioItem = displayCastFeeFlgValue;
            ctrl.radioItem2 = createCastListFlgValue;

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            ctrl.checkEmail = function (email) {
                if (email && email !== emailOrganizer) {
                    organizerResource.validateEmail({email: email}, function (data) {
                        ctrl.emailExists = data.data;
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                } else {
                    ctrl.emailExists = false;
                }
            };

            ctrl.selectTestFlg = function (value) {
                ctrl.organizer.testFlg = value
            }
        }
    ]);
})();
