(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerEntryAlreadyResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/offer/recruitment/done/:id', { id:'@id' }, {
            getListPage: { method:'GET', url:'/enterprise/api/offer/recruitment/done' }
        });
    }])
})();
