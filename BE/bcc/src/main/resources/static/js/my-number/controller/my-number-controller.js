(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('MynumberController',["errorHandler", "$scope", "$rootScope", "$routeParams", "$window", "$modal", 'myNumberResource', 'blockUI',
        function(errorHandler, $scope, $rootScope, $routeParams, $window, $modal, myNumberResource, blockUI) {
            var ctrl = this;

            /**
             * イニシャライザ
             */
            ctrl.init = function(csrfToken) {
                ctrl.isConfirm = false;
                ctrl.isComplete = false;
                ctrl.data = {};
                ctrl.csrf = csrfToken;
            }

            /**
             * 確認画面へ
             */
            ctrl.toConfirm = function() {

                for (var step = 0; step < 4; step++) {
                    ctrl.confirmImage(step + 1);
                }

                if (ctrl.data.name && ctrl.data.image1.length > 0) {
                    ctrl.isConfirm = true;
                }
            }

            /**
             * 確認画面から修正
             */
            ctrl.back = function() {
                ctrl.isConfirm = false;
            }

            /**
             * 登録
             */
            ctrl.submit = function() {
                blockUI.start();
                // save
                myNumberResource.register({data: ctrl.data, csrf: ctrl.csrf},
                    function(data) {
                        blockUI.stop();
                        ctrl.isConfirm = false;
                        ctrl.isComplete = true;
                    }, function(error) {

                    }
                );
            }

            /**
             * 確認画像の抽出
             *
             * @param number
             */
            ctrl.confirmImage = function(number) {

                var id = 'image_' + number;

                if (document.getElementById(id).getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
                    var copiedImage = angular.copy(document.getElementById(id).getElementsByClassName("dropzoneImageThumb")[0]);
                    var registerdImage = copiedImage.style.backgroundImage;

                    if (registerdImage.substr(0,5) != 'url(\"') {
                        registerdImage = '\"' + registerdImage;
                    }

                    if (registerdImage.substr(-2) != '\")') {
                        registerdImage = registerdImage + '\"';
                    }

                    registerdImage = registerdImage.slice(5);
                    registerdImage = registerdImage.slice(0, -2);
                    ctrl['previewImage_' + number] = registerdImage;
                } else {
                    ctrl['previewImage_' + number] = undefined;
                }

            }

        }]);
})();
