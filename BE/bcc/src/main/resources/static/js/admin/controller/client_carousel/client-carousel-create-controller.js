(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientCarouselCreateController',
        ['$scope', '$modalInstance', 'jobTemplateResource', 'errorHandler', '$timeout', 'bootstrapModal', 'prefectureValue', 'hourValue', 'minValueShort', '$q', '$window', 'inputValidator','clientCarouselResource',
            function ($scope, $modalInstance, jobTemplateResource, errorHandler, $timeout, bootstrapModal, prefectureValue, hourValue, minValueShort, $q, $window, inputValidator, clientCarouselResource) {
                var ctrl = this;

                ctrl.clientCarousel = {
                        target: 0,
                        status: 0,
                        bannerImg: null,
                    };
                ctrl.isUrl = true;


                ctrl.save = function () {
                    clientCarouselResource.create(ctrl.clientCarousel, function (data) {
                        bootstrapModal.alert('オファーテンプレートが保存されました').result.then(function () {
                            $window.location.reload();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                };

                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                };

                ctrl.isMatch = function(checkValue, key){
                    return angular.equals(checkValue, key);
                };

                ctrl.selectTarget = function (target) {
                    ctrl.clientCarousel.target = target;
                };

                ctrl.selectStatus = function (status) {
                    ctrl.clientCarousel.status = status;
                };

                ctrl.validateURL = function (url) {
                    var pattern = /^(http|https):\/\/.*/;
                    ctrl.isUrl = pattern.test(url);
                };
            }
        ]);

})();