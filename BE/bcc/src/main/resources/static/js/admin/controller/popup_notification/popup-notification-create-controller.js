(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('PopupNotificationCreateController',
        ['$scope', '$modalInstance', 'jobTemplateResource', 'errorHandler', '$timeout', 'bootstrapModal', 'prefectureValue', 'hourValue', 'minValueShort', '$q', '$window', 'popupNotificationResource', 'inputValidator',
            function ($scope, $modalInstance, jobTemplateResource, errorHandler, $timeout, bootstrapModal, prefectureValue, hourValue, minValueShort, $q, $window, popupNotificationResource, inputValidator) {
                var ctrl = this;
                ctrl.inputTitleError = false
                ctrl.inputSentenceError = false
                ctrl.inputLinkError = false
                ctrl.save = function () {

                    popupNotificationResource.updateOrCreate(
                        {
                            title: ctrl.popupNotification.title,
                            leadSentence: ctrl.popupNotification.leadSentence,
                            image: ctrl.popupNotification.image,
                            linkName: ctrl.popupNotification.linkName,
                            url: ctrl.popupNotification.url,
                            publicState: ctrl.popupNotification.publicState
                        }, function (data) {
                            bootstrapModal.alert('オファーテンプレートが保存されました').result.then(function () {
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

                ctrl.validateInputTitle = function () {
                    var inputValue = ctrl.popupNotification.title;
                    ctrl.inputTitleError = inputValidator.checkConstainMachineDependentCharater(inputValue);
                };

                ctrl.validateInputSentence = function () {
                    var inputValue = ctrl.popupNotification.leadSentence;
                    ctrl.inputSentenceError = inputValidator.checkConstainMachineDependentCharater(inputValue);
                };

                ctrl.validateInputLink = function () {
                    var inputValue = ctrl.popupNotification.linkName;
                    ctrl.inputLinkError = inputValidator.checkConstainMachineDependentCharater(inputValue);
                };

                ctrl.popupNotification = {}
                ctrl.popupNotification.publicState = true;

                if (!ctrl.popupNotification.image) {
                    ctrl.popupNotification.image = [];
                }
                $scope.$watchGroup(["ctrl.popupNotification.leadSentence", "ctrl.popupNotification.image[0]"], function () {
                    if (!ctrl.popupNotification.leadSentence && (!ctrl.popupNotification.image[0] || !ctrl.popupNotification.image)) {
                        ctrl.required = true;
                    } else {
                        ctrl.required = false;
                    }
                });
            }
        ])

})();
