(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('snsDraftResource', ['$resource', function($resource) {
        return $resource('/admin/api/sns-post-draft/:id', { id:'@id' }, {
            getPage: {
                method:'POST',
                url:'/admin/api/sns-post-draft/search',
            },
            updateEditRequestAndStt:{
                method: 'POST',
                url:'/admin/api/sns-post-draft/edit'
            }

        });
    }]);
})();