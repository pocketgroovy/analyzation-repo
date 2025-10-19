(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('settlementSubscriberResource', ['$resource', function($resource) {
        return $resource('/client/api/job/subscriber/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/settlement/subscriber/:id/:jobid/:number/:size' },
            getSubscriberStatusCount: { method:'GET', url:'/client/api/job/subscriber/:id/count' }
        });
    }]);
})();