(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('clientResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/client/list/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/enterprise/api/client/list/:number' },
            offerPage: { method:'GET', url:'/enterprise/api/client/list/offer/:number' }
        });
    }]);
})();
