(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('snsInsightResource', ['$resource', function($resource) {
        return $resource('/admin/api/sns-post-insight/:id', { id:'@id' }, {
            getPage: {
                method:'POST',
                url:'/admin/api/sns-post-insight/search',
            }

        });
    }]);
})();