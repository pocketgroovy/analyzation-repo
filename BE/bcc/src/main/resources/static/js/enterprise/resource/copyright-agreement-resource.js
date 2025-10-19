(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('copyrightAgreementResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/cast/copyright-agreement', { id:'@id' }, {
            getPage: { method:'GET', url:'/enterprise/api/cast/copyright-agreement/:userId/:number/:size' },
        });
    }]);
})();
