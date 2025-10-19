(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerHistoryResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/offer/history/:id', { id:'@id' }, {
            getListPage: { method:'GET', url:'/enterprise/api/offer/history/' },
            getListStatement: {method:'GET', url:'/enterprise/api/payment-statement'}
        });
    }])
})();
