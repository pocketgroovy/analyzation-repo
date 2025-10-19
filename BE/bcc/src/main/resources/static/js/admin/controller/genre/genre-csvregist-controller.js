(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('GenreCsvRegistController', ['errorHandler', '$scope', '$modalInstance', '$q', 'bootstrapModal', '$timeout', 'genre','genreResource',
        function(errorHandler, $scope, $modalInstance, $q, bootstrapModal, $timeout, genre, genreResource) {
            var ctrl = this;

            ctrl.genre = genre;
            ctrl.modalTitle = "タグ管理 > ";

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
                        genreResource.validate(ctrl.csv, function(data) {
                            ctrl.validateResult = data.result;
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                    }else{
                        ctrl.fileType = true;
                    }
                }
            });
            
            ctrl.regist = function(){
                genreResource.registCsv({id:ctrl.genre.id, csv:ctrl.csv}, function(data) {
                    bootstrapModal.alert('該当するキャストを登録しました。').result.then(function () {
                        ctrl.csv = null;
                        ctrl.fileType = false;
                        ctrl.validateResult = 0;
                        ctrl.fileName =  null;
                        angular.element(document.getElementById('registcsv')).val(null);
                        $modalInstance.dismiss();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();
