(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('GenreRegisterController',
        ['$scope', '$modalInstance', 'genreResource', 'errorHandler', '$timeout', 'bootstrapModal', 'genre', '$q', '$window', '$modal',
        function($scope, $modalInstance, genreResource, errorHandler, $timeout, bootstrapModal, genre, $q, $window, $modal) {
            var ctrl = this;
            var forms = $scope.forms = {};

            //agency-list-controllerから受け渡し
            ctrl.genre = genre.genre;
            ctrl.newFlag = genre.newFlag;

            if (ctrl.newFlag) {
                ctrl.confirmHeader = "ジャンルタグ新規登録";
                ctrl.action = "登録";
            } else {
                ctrl.confirmHeader = "ジャンルタグ編集";
                ctrl.action = "保存";

                genreResource.getTag({ id: ctrl.genre.id }, function (data) {

                    ctrl.genre.userId = data.userId;
    
                    genreResource.getProductionList({id : ctrl.genre.userId}, function (data) {
                        ctrl.productionList = data;
                        
                        if(ctrl.genre.userId != null) {
                            ctrl.productionList.unshift({name : '', userId : 0});
                        }
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
        
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            ctrl.displayAreaStatus = {
                0 : false,
                1 : true
            };

            // キャンセル
            ctrl.dismiss = function () {
              $modalInstance.dismiss();
            }

            // 保存
            ctrl.save = function(genre) {

                if (ctrl.newFlag) {
                    genreResource.save(genre, function (data) {
                        $modalInstance.close();
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                } else {
                    genreResource.edit(genre, function (data) {
                        bootstrapModal.alert('保存しました。').result.then(function () {
                           $modalInstance.close();
                        });
                    }, function (err) {
                    errorHandler.handle(err);
                        console.log(err);
                    });
                }
            }

            ctrl.setTag = function(genre) {

                genre.displayAreaPublic = Number(genre.displayAreaPublic);
                genre.displayAreaCastManagement = Number(genre.displayAreaCastManagement);
                genre.displayAreaCandidateList = Number(genre.displayAreaCandidateList);
                genre.displayAreaSearch = Number(genre.displayAreaSearch);

                genreResource.create(genre, function (data) {
                    bootstrapModal.alert('タグ画像設定をしました。').result.then(function () {
                       $modalInstance.close();
                    });
                }
            , function (err) {
                errorHandler.handle(err);
                    console.log(err);
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            // 削除
            // ctrl.delete = function() {
            //     ctrl.genre.deleteFlag = true;
            //     genreResource.save(ctrl.genre, function (data) {
            //         bootstrapModal.alert('ジャンルタグを削除しました').result.then(function () {
            //             $window.location.reload();
            //         });
            //     }, function (err) {
            //         errorHandler.handle(err);
            //         console.log(err);
            //     });
            // };


        }
    ]);
})();
