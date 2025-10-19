(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('subscriberResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/subscriber/:id', { id:'@id' });
    }]);
})();