(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerEntrySuggestionResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/offer/recruitment/suggestion/:id', { id:'@id' }, {
            getListPage: { method:'GET', url:'/enterprise/api/offer/recruitment/suggestion' }
        });
    }])
})();
