(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobSubscriberResource', ['$resource', function($resource) {
        return $resource('/client/api/job/subscriber/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/job/subscriber/:id/:number/:size' },
            getList: { method:'GET', isArray:true, url:'/client/api/job/subscriber/list/:id' },
            getSubscriberStatusCount: { method:'GET', url:'/client/api/job/subscriber/:id/count' }
        });
    }]);
})();