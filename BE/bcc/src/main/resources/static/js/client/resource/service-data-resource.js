(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('serviceDataResource', ['$resource', function($resource) {
        return $resource('/api/services/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/api/services/:number/:size' },
            checkLoginId: { method:'GET', url:'/api/accounts/checkLoginId' },
            getPayments: { method:'GET', url:'/api/services/payments/:id', isArray:true },
            generateService: { method:'POST', url:'/api/services/generate/:id' }
        });
    }]);
})();