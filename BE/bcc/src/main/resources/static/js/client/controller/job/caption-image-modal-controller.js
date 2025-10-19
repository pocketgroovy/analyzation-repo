(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CaptionImageController',
        ['$scope', 'jobPastOfferResource', '$modalInstance', 'errorHandler', '$timeout', '$modal', 'bootstrapModal','$q', '$window', 'image', 'caption', 'inputValidator',
            function($scope, jobPastOfferResource, $modalInstance, errorHandler, $timeout, $modal, bootstrapModal, $q, $window, image, caption, inputValidator) {
                var ctrl = this;
                ctrl.image = image;
                ctrl.captionImage = caption;

                // 閉じる
                ctrl.close = function () {
                    $modalInstance.close();
                }

                ctrl.ok = function () {
                    $modalInstance.close(ctrl.captionImage);
                }

                ctrl.validateCaptionImage = function () {
                    var inputValue = ctrl.captionImage;
                    ctrl.captionImageError = inputValidator.checkConstainMachineDependentCharater(inputValue);
                };
            }
        ]);
})();