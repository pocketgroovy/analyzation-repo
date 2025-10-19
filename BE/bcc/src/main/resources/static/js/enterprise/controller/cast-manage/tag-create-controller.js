(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('TagCreateController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'errorHandler', '$modalInstance', 'enterpriseTagsResource',
            function($scope, $modal, $window, bootstrapModal, errorHandler, $modalInstance, enterpriseTagsResource) {

                let ctrl = this;
                ctrl.tag = {};

                /**
                 * タグ登録
                 */
                ctrl.save = function() {
                    bootstrapModal.confirm('タグを登録します。よろしいですか？', 'タグ登録').result.then(function () {
                        enterpriseTagsResource.create(ctrl.tag,
                            function (data) {
                                $window.location.reload();
                            }, function (err) {
                                //errorHandler.handle(err);
                            }
                        );
                    }, function(err) {
                        errorHandler.handle(err);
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
