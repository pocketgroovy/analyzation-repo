(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('NotificationController',
        ['$scope', '$modal', '$window',
            function($scope, $modal, $window) {
                let ctrl = this;

                ctrl.init = function(page) {
                    ctrl.page = page;
                    ctrl.page.number ++;
                };

                ctrl.openModal = function() {
                    $modal.open({
                        templateUrl: 'tag_edit',
                        controller: 'IndexController as ctrl',
                        size: 'lg'
                    });

                }

                /**
                 * ページ切り替え
                 */
                ctrl.changePagination = function () {
                    $window.location.href = "/enterprise/info?p=" + ctrl.page.number;
                }

            }
        ]);
})();
