(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerEntryPossibleResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/offer/recruitment/possible/:id', { id:'@id' }, {
            getListPage: { method:'GET', url:'/enterprise/api/offer/recruitment/possible' }
        });
    }])
})();
