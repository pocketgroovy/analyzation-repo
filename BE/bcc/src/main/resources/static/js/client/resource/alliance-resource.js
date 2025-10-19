(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('allianceResource', ['$resource', function($resource) {
        return $resource('/client/api/alliance/:id', { id:'@id' }, {
            getDetail: { method:'GET', url:'/alliance/api/detail' }
        });
    }]);
})();