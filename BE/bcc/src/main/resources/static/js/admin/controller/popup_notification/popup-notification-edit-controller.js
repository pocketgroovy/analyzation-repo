(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('PopupNotificationEditController',
        ['$scope', '$modalInstance', 'jobTemplateResource', 'errorHandler', '$timeout', 'bootstrapModal', 'prefectureValue', 'hourValue', 'minValueShort', '$q', '$window', 'popupNotificationResource', 'popupNotification', 'inputValidator',
            function ($scope, $modalInstance, jobTemplateResource, errorHandler, $timeout, bootstrapModal, prefectureValue, hourValue, minValueShort, $q, $window, popupNotificationResource, popupNotification, inputValidator) {
                var ctrl = this;
                ctrl.popupNotification = popupNotification;

                ctrl.inputTitleError = inputValidator.checkConstainMachineDependentCharater(ctrl.popupNotification.title);
                ctrl.inputSentenceError = inputValidator.checkConstainMachineDependentCharater(ctrl.popupNotification.leadSentence);
                ctrl.inputLinkError = inputValidator.checkErrorUrlInputField(ctrl.popupNotification.linkName);

                ctrl.save = function () {
                    popupNotificationResource.updateOrCreate(ctrl.popupNotification, function (data) {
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

                ctrl.delete = function () {
                    popupNotificationResource.delete({ id: ctrl.popupNotification.id }, function (data) {
                        bootstrapModal.alert('案件テンプレートが削除されました').result.then(function () {
                            $window.location.reload();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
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
