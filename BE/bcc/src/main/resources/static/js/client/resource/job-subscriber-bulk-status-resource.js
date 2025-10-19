(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobSubscriberBulkStatusResource', ['$resource', function($resource) {
        return $resource('/client/api/job/status-update/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/job/status-update/:number/:size' }
        });
    }])
    .factory('jobSubscriberSendAllMessage', ['$resource', function($resource) {
    	return $resource('/client/api/job/broadcast/:id', { id:'@id'});
    }])
    .factory('jobSubscriberCheckAllStatusResource', ['$resource', function($resource) {
        return $resource('/client/api/job/status-selection/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/job/status-selection/:number/:size' }
        });
    }]);
})();