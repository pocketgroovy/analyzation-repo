(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobSubscriberSendAllMessage', ['$resource', function($resource) {
    	return $resource('/admin/api/job/broadcast/:clientId/:id', { id:'@id', clientId:'@clientId'});
    }]);
})();