(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobNotPublicTagResource', ['$resource', function($resource) {
        return $resource('/admin/api/jobNotPublicByTag/:id', { id:'@id' }, {
            findAllTagsByJobId: {
                method:'GET',
                url:'/admin/api/findAllTagsByJobId/:jobId',
                isArray: true
            }
        });
    }]);
})();