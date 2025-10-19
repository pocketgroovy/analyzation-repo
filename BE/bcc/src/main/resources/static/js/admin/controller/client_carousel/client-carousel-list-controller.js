(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientCarouselListController', ['errorHandler', '$scope', '$modal', '$q', 'bootstrapModal', '$window', 'clientCarouselResource',
        function (errorHandler, $scope, $modal, $q, bootstrapModal, $window, clientCarouselResource) {
            var ctrl = this;

            // Initialize carousel data
            ctrl.carouselData = [];

            console.log("clientCarouselResource", clientCarouselResource);

            ctrl.delete = function (id) {
                clientCarouselResource.delete({ id: id }, function (data) {
                    bootstrapModal.alert('削除が完了しました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            ctrl.create = function () {
                $modal.open({
                    templateUrl: 'client_carousel_create_modal',
                    controller: 'ClientCarouselCreateController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                        clientCarousel: function () {
                            return {
                                clientCarousel: angular.copy(ctrl.clientCarousel)
                            };
                        }
                    }
                });
            };

            ctrl.edit = function (id) {
                clientCarouselResource.getClientCarousel({ id: id },
                    function (data) {
                        ctrl.clientCarousel = data;
                        $modal.open({
                            templateUrl: 'client_carousel_edit_modal',
                            controller: 'ClientCarouselEditController as ctrl',
                            size: 'lg',
                            backdrop: 'static',
                            resolve: {
                                clientCarousel: function () {
                                    return {
                                        clientCarousel: angular.copy(ctrl.clientCarousel)
                                    };
                                }
                            }
                        });
                    });
            };

            ctrl.drop = function(previousIndex, currentIndex) {
                if (previousIndex !== currentIndex) {

                    var movedItem = ctrl.carouselData.splice(previousIndex, 1)[0];
                    ctrl.carouselData.splice(currentIndex, 0, movedItem);

                    ctrl.carouselData.forEach(function(item, index) {
                        item.displayOrder = index + 1;
                    });

                    var newDisplayOrder = currentIndex + 1;
                    var ShiftDisplayOrderDto = {
                        newDisplayOrder: newDisplayOrder
                    };

                    var id = movedItem.id;

                    clientCarouselResource.updateDrag({ id: id }, ShiftDisplayOrderDto, function(response) {
                    }, function(error) {
                        errorHandler.handle(error);
                    });
                }
            };
        }]);


    app.directive('dragDropItem', function () {
        return {
            restrict: 'A',
            link: function (scope, element, attrs) {

                const dragDropItem = element[0];

                element.attr('draggable', true);
                element.addClass('drag-item');

                element.on('dragstart', (event) => {
                    console.log('Drag started');
                    const index = scope.$index;
                    event.dataTransfer.setData('text/plain', index);
                    element.addClass('dragging');
                });

                element.on('dragend', (event) => {
                    element.removeClass('dragging');
                });

                dragDropItem.addEventListener('dragstart', (event) => {
                    event.dataTransfer.setData('text/plain', index);
                    element.addClass('dragging');
                });

                dragDropItem.addEventListener('dragend', () => {
                    element.removeClass('dragging');
                });

            }

        };
    });

    app.directive('dragDropList', function () {
        return {
            restrict: 'A',
            link: function (scope, element, attrs) {
                const dragDropList = element[0];

                dragDropList.addEventListener('drop', (event) => {
                    event.preventDefault();
                    const previousIndex = parseInt(event.dataTransfer.getData('text/plain'), 10);
                    const currentIndex = Array.from(dragDropList.children).indexOf(event.target.closest('.drag-item'));

                    if (previousIndex !== currentIndex && currentIndex !== -1) {
                        scope.$apply(function () {
                            scope.ctrl.drop(previousIndex, currentIndex);
                        });
                    }
                });

                dragDropList.addEventListener('dragover', (event) => {
                    event.preventDefault();
                });
            }
        };
    });
})();
