(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('PaymentStatementController',
        ['$window','offerHistoryResource',
            function ($window,offerHistoryResource) {
                let ctrl = this;
                ctrl.init = function (page) {
                    ctrl.page = page;
                }
                    ctrl.getPage = function() {
                    offerHistoryResource.getListStatement({
                        pageNumber: ctrl.page.metadata.pageNumber,
                        pageSise: 20
                    }, function (data) {
                        ctrl.page = data;
                        ctrl.page.number++;
                    }, function (err) {
                        // errorHandler.handle(err);
                    });
                };
            }
        ]);
})();
