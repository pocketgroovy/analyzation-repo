(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('OfferTypeEditController',
        ['$scope', '$modalInstance', 'offerTypeResource', 'errorHandler', '$timeout', 'bootstrapModal', 'prefectureValue', 'hourValue', 'minValueShort', '$q', '$window', '$modal', '$rootScope', 'informationPlaceValue', 'recommendLevelValue', 'offerType','allianceDomainsOfferType','ccOfferType',
            function ($scope, $modalInstance, offerTypeResource, errorHandler, $timeout, bootstrapModal, prefectureValue, hourValue, minValueShort, $q, $window, $modal, $rootScope, informationPlaceValue, recommendLevelValue, offerType,allianceDomainsOfferType,ccOfferType) {
                var ctrl = this;
                ctrl.offerType = offerType;
                offerTypeResource.getOfferFieldRequire({id:ctrl.offerType.id}, function (data) {
                    ctrl.offerFieldRequire = data;
                });
                ctrl.save = function () {
                    checkCCOfferType();
                    if(addListAllianceOfferType != null && addListAllianceOfferType.length > 0){
                        ctrl.offerType.listAllianceOfferType = addListAllianceOfferType;
                    }
                    if(deleteListAllianOfferType!= null && deleteListAllianOfferType.length > 0){
                        ctrl.offerType.deleteAllianceOfferType = deleteListAllianOfferType;
                    }
                    offerTypeResource.edit({
                        offerType: ctrl.offerType,
                        fieldRequire: ctrl.offerFieldRequire,
                        id: ctrl.offerType.id,
                        listAllianceOfferType: ctrl.offerType.listAllianceOfferType,
                        deleteAllianceOfferType: ctrl.offerType.deleteAllianceOfferType
                    }, function (data) {
                        bootstrapModal.alert('「依頼したいこと」が保存られました。').result.then(function () {
                            $window.location.reload();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                }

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
                ctrl.ccOfferTypeChecked = false;

                var addListAllianceOfferType = [];
                var deleteListAllianOfferType = [];

                allianceDomainsOfferType.query({offerTypeId :ctrl.offerType.id }
                , function (data){
                        ctrl.alliances = data;
                        ctrl.alliances.forEach(function (alliance) {
                            alliance.allianceChecked = alliance.hasOfferType == 1;
                        });
                });
                var ccOfferTypeDefault;
                ccOfferType.query({offerTypeId :ctrl.offerType.id }
                    , function (data){
                        if(data.length > 0){
                            ctrl.ccOfferType = data;
                            ctrl.ccOfferTypeChecked = true;
                            ccOfferTypeDefault = data;

                        }
                    });

                //HBLAB 20210311 Add functions when check and uncheck the checkboxes
                ctrl.changeShowEnvironmentCC = function () {
                    if (ctrl.ccOfferTypeChecked) {
                        ctrl.ccTemplateChecked = true;
                    } else {
                        ctrl.ccTemplateChecked = false;
                    }
                };

                function checkCCOfferType(){
                    if(ctrl.ccOfferTypeChecked){
                        if(!ctrl.ccOfferType){
                            addNewCCOfferType();
                        }
                    }else {
                        if(ctrl.ccOfferType){
                            deleteCCOfferType();
                        }
                    }
                }

                ctrl.changeShowEnvironment = function (alliance) {
                    if (alliance.allianceChecked) {
                        alliance.allianceChecked = true;
                        var addAllianceOfferType = {};
                        if(alliance.hasOfferType != 1){
                            addAllianceOfferType.allianceId = alliance.id;
                            addAllianceOfferType.offerTypeId = ctrl.offerType.id;
                            addListAllianceOfferType.push(addAllianceOfferType);
                        }
                        deleteListAllianOfferType = deleteListAllianOfferType.filter(function (x) {return x.allianceId != alliance.id});
                    } else {
                        alliance.allianceChecked = false;
                        var deleteAllianOfferType = {};
                        if(alliance.hasOfferType == 1){
                            deleteAllianOfferType.allianceId = alliance.id;
                            deleteAllianOfferType.offerTypeId = ctrl.offerType.id;
                            deleteListAllianOfferType.push(deleteAllianOfferType);
                        }
                        addListAllianceOfferType = addListAllianceOfferType.filter(function (x) {return x.allianceId != alliance.id});
                    }
                }

                function addNewCCOfferType(){
                    ccOfferType.add({offerTypeId: ctrl.offerType.id}, function (data) {

                    }, function (err) {
                        errorHandler.handle(err);
                    });
                }

                function deleteCCOfferType(){
                    ccOfferType.delete({offerTypeId: ctrl.offerType.id}, function (data) {

                    }, function (err) {
                        errorHandler.handle(err);
                    });
                }

                //HBLAB 20210311 End

            }
        ])
        .config(["datepickerConfig", "datepickerPopupConfig", function (datepickerConfig, datepickerPopupConfig) {
            // カレンダーUIの設定
            angular.extend(datepickerConfig, {
                showWeeks: false,
                formatDay: 'd'
            });

            angular.extend(datepickerPopupConfig, {
                currentText: '今日',
                clearText: 'クリア',
                closeText: '閉じる'
            });
        }]);
})();
