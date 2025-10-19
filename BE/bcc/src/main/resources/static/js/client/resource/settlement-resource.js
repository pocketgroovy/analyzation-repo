(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('settlementResource', ['$resource', function($resource) {
        return $resource('/client/api/settlement/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/settlement/:number/:size' },
            getSettledSubscriber: { method:'GET', url:'/client/api/settlement/subscriber/:id' }
        });
    }]);
})();