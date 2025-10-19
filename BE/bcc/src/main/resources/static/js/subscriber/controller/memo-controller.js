(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('MemoController',
        ['$scope', '$modalInstance', 'memoResource', 'errorHandler', '$timeout', 'bootstrapModal', '$q', '$window','subscriber', '$modal','memo', 'csrf',
            function ($scope, $modalInstance, memoResource, errorHandler, $timeout, bootstrapModal, $q, $window,subscriber, $modal, memo, csrf) {
                var ctrl = this;
                ctrl.cadidateMemo = memo;
                ctrl.subscriber = subscriber;
                ctrl.checkButtonAdd = true;
                ctrl.checkButtonUpdate = false;
                ctrl.checkButtonDelete = false;
                if(ctrl.cadidateMemo.id){
                    ctrl.checkButtonAdd = false;
                    ctrl.checkButtonUpdate = true;
                    if(ctrl.cadidateMemo.delete){
                        ctrl.checkButtonUpdate = false;
                        ctrl.checkButtonDelete = true;
                    }
                }
                if(ctrl.subscriber.subscriberId){
                    ctrl.cadidateMemo.subscriberId = ctrl.subscriber.subscriberId;
                }else {
                    ctrl.cadidateMemo.offerId = ctrl.subscriber.offerId;
                }
                var forms = $scope.forms = {};
                ctrl.save = function () {
                    memoResource.add({candidateMemo:ctrl.cadidateMemo, csrf:csrf}, function (data) {
                        ctrl.dismiss();
                    }, function (err) {
                        ctrl.dismiss();
                    });
                }
                ctrl.edit = function () {
                    memoResource.edit({candidateMemo:ctrl.cadidateMemo, csrf:csrf, id:ctrl.cadidateMemo.id}, function (data) {
                        ctrl.dismiss();
                    }, function (err) {
                        ctrl.dismiss();
                    });
                }

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }

                ctrl.delete = function () {
                    memoResource.deleteMemo({id:ctrl.cadidateMemo.id}, function (data) {
                        ctrl.dismiss();
                    }, function (err) {
                        ctrl.dismiss();
                    });
                }

            }
        ])


})();