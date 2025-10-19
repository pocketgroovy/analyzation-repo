(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('UpdateRewardController',
        ['errorHandler', '$scope', '$modal', '$q', 'bootstrapModal', '$timeout','updateRewardResource',
        function(errorHandler, $scope, $modal, $q, bootstrapModal, $timeout,updateRewardResource) {
            var ctrl = this;


            function getExtension(fileName) {
                var ret;
                if (!fileName) {
                  return ret;
                }
                var fileTypes = fileName.split(".");
                var len = fileTypes.length;
                if (len === 0) {
                  return ret;
                }
                ret = fileTypes[len - 1];
                return ret;
            }

            ctrl.fileType = false;
            ctrl.validateResult = 0;
            $scope.$watch('ctrl.csv', function(data) {
                ctrl.fileType = false;
                ctrl.validateResult = 0;
                if(data != null){
                    ctrl.fileName = data.name;
                    if(getExtension(data.name).toLowerCase() === "csv"){
                        updateRewardResource.validate(ctrl.csv, function(data) {
                            ctrl.validateResult = data.result;
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                    }else{
                        ctrl.fileType = true;
                    }
                }
            });

            ctrl.upload = function(){
                updateRewardResource.uploadCsv(ctrl.csv, function(data) {
                    bootstrapModal.alert('著名人実績報酬が更新されました').result.then(function () {
                        ctrl.csv = null;
                        ctrl.fileType = false;
                        ctrl.validateResult = 0;
                        ctrl.fileName =  null;
                        angular.element(document.getElementById('reward')).val(null);
                    });
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

        }
    ]);
})();
