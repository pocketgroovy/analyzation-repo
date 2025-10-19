(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobSubscriberResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/job/subscriber/:id', { id:'@id' }, {
            getSubscriberStatusCount: { method:'GET', url:'/enterprise/api/job/subscriber/:id/count' }
        });
    }]);
})();