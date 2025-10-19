(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('TagEditController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'errorHandler', '$modalInstance', 'enterpriseTagsResource', 'tag',
            function($scope, $modal, $window, bootstrapModal, errorHandler, $modalInstance, enterpriseTagsResource, tag) {

                let ctrl = this;
                ctrl.tag = tag;

                /**
                 * タグ登録
                 */
                ctrl.save = function() {
                    bootstrapModal.confirm('タグを修正します。よろしいですか？', 'タグ編集').result.then(function () {
                        enterpriseTagsResource.edit(ctrl.tag,
                            function (data) {
                                $window.location.reload();
                            }, function (err) {
                                console.log(err);
                                //errorHandler.handle(err);
                            }
                        );
                    }, function (err) {

                    });
                }

                /**
                 * close modal.
                 */
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }

                ctrl.fileType = false;
                ctrl.validateResult = 0;
                ctrl.successUpload = false;
                $scope.$watch('ctrl.csv', function(data) {
                    ctrl.fileType = false;
                    ctrl.validateResult = 0;
                    if (data != null) {
                        ctrl.fileName = data.name;
                        if (getExtension(data.name).toLowerCase() === "csv") {
                            enterpriseTagsResource.uploadCsv(ctrl.csv, function(data) {
                                let profileCodes = [];
                                data.forEach(function(profileCode) {
                                    if (typeof(profileCode) == "string" || profileCode instanceof String) {
                                        profileCodes.push(profileCode);
                                    }
                                })
                                ctrl.tag.profileCodes = profileCodes.join(',');
                                ctrl.successUpload = true;
                                ctrl.countProfileCodes = profileCodes.length;
                            }, function (err) {

                                //errorHandler.handle(err);
                            });
                        } else {
                            ctrl.fileType = true;
                        }
                    }
                });

                function getExtension(fileName) {
                    let ret;
                    if (!fileName) {
                        return ret;
                    }
                    let fileTypes = fileName.split(".");
                    let len = fileTypes.length;
                    if (len === 0) {
                        return ret;
                    }
                    ret = fileTypes[len - 1];
                    return ret;
                }
            }
        ]);
})();
