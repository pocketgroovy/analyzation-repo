(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AllianceRegisterController',
        ['$scope', '$modalInstance', 'allianceResource', 'errorHandler', '$timeout', 'bootstrapModal', 'prefectureValue', 'hourValue', 'minValueShort', '$q', '$window', '$modal', '$rootScope', 'informationPlaceValue',
            function ($scope, $modalInstance, allianceResource, errorHandler, $timeout, bootstrapModal, prefectureValue, hourValue, minValueShort, $q, $window, $modal, $rootScope, informationPlaceValue) {
                var ctrl = this;
                ctrl.alliance = {};

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
                           
                ctrl.save = function () {
                    ctrl.alliance.status=1;  
                    allianceResource.add(ctrl.alliance, function (data) {
                        bootstrapModal.alert('アライアンスが登録されました').result.then(function () {
                            $window.location.reload();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                }
                

                ctrl.datePicker = function($event, openFlag){
                    // カレンダーUIの設定
                    $event.preventDefault();
                    $event.stopPropagation();
                    $timeout(function () {
                        ctrl[openFlag] = !ctrl[openFlag];
                    });
                }
    
            }
        ])
})();
