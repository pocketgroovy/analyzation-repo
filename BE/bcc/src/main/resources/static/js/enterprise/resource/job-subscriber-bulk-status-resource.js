(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobSubscriberSendAllMessage', ['$resource', function($resource) {
        return $resource('/enterprise/api/job/broadcast/:id', { id:'@id'});


    }]) .factory('jobSubscriberCheckAllStatusResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/job/status-selection/:id', { id:'@id' });
    }]);
})();