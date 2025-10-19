(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AllianceSettingProfileController',
        ['$scope', '$modalInstance', 'allianceResource', 'errorHandler', '$timeout', 'bootstrapModal', '$q', '$window', '$modal', '$rootScope', 'allianceCustom',
            function ($scope, $modalInstance, allianceResource, errorHandler, $timeout, bootstrapModal, $q, $window, $modal, $rootScope, allianceCustom) {
                var ctrl = this;
                ctrl.basicInfoList = [false, false, false, false, false, false, false];
                ctrl.allianceCustom = allianceCustom;
                ctrl.exclusiveProfileList = [false, false, false, false, false];
                ctrl.basicInfo = ["生年月日", "性別", "在住", "出身都道府県", "職業", "身長", "SNS", "所属プロダクション"];
                ctrl.exclusiveProfile = ["未婚・既婚", "子供", "体重", "スリーサイズ", "靴のサイズ"];

                ctrl.initAllianceProfileSetting = function () {
                    allianceResource.getAllianceProfileLimited({id: ctrl.allianceCustom.allianceId}, function (data) {
                        // Call success
                        if (data) {
                            ctrl.basicInfoList = data.basicInfo.split(',').map(item => item === '1');
                            ctrl.exclusiveProfileList = data.exclusiveInfo.split(',').map(item => item === '1');
                            ctrl.changeBasicInfo();
                            ctrl.changeExclusiveProfile();
                        }
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                };

                ctrl.changeBasicInfoAll = function () {
                    if (ctrl.ccAllBasicInfo) {
                        ctrl.basicInfoList = [true, true, true, true, true, true, true, true];
                    } else {
                        ctrl.basicInfoList = [false, false, false, false, false, false, false, false];
                    }
                };
                ctrl.changeBasicInfo = function () {
                    ctrl.ccAllBasicInfo = !ctrl.basicInfoList.includes(false);
                };

                ctrl.changeExclusiveProfileAll = function () {
                    if (ctrl.ccAllExclusiveInfo) {
                        ctrl.exclusiveProfileList = [true, true, true, true, true];
                    } else {
                        ctrl.exclusiveProfileList = [false, false, false, false, false];
                    }
                };
                ctrl.changeExclusiveProfile = function () {
                    ctrl.ccAllExclusiveInfo = !ctrl.exclusiveProfileList.includes(false);
                };

                /**
                 * 保存
                 */
                ctrl.save = function (id) {
                    ctrl.alliance = {
                        allianceId: id,
                        basicInfo: ctrl.basicInfoList.map(item => item ? 1 : 0).join(','),
                        exclusiveInfo: ctrl.exclusiveProfileList.map(item => item ? 1 : 0).join(',')
                    };
                    allianceResource.editProfileLimited({alliance: ctrl.alliance, id: id}, function (data) {
                        // Save success
                        bootstrapModal.alert('非表示設定を保存が完了しました。', 'プロフィール非表示設定 保存完了').result.then(function () {
                            $modalInstance.dismiss();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                };

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                };
            }
        ]);
})();
