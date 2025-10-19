(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('OfferTypeRegisterController',
        ['$scope', '$modalInstance', 'offerTypeResource', 'errorHandler', '$timeout', 'bootstrapModal', 'prefectureValue', 'hourValue', 'minValueShort', '$q', '$window', '$modal', '$rootScope', 'informationPlaceValue',
            function ($scope, $modalInstance, offerTypeResource, errorHandler, $timeout, bootstrapModal, prefectureValue, hourValue, minValueShort, $q, $window, $modal, $rootScope, informationPlaceValue) {
                var ctrl = this;
                ctrl.offerType = {};
                ctrl.offerType.status = 1;
                var forms = $scope.forms = {};
                ctrl.save = function () {
                    offerTypeResource.add({
                        offerType: ctrl.offerType,
                        fieldRequire: ctrl.fieldRequire
                    }, function (data) {
                        bootstrapModal.alert('「依頼したいこと」が保存されました。').result.then(function () {
                            $window.location.reload();
                        });
                    }, function (err) {
                        bootstrapModal.alert(err.data.message, '<b>エラーが発生しました</b>').result.then(function () {
                            // $window.location.reload();
                        });
                    });
                }







                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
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
