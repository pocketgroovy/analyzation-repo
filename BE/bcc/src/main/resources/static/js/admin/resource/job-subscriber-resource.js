(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobSubscriberResource', ['$resource', function($resource) {
        return $resource('/admin/api/job/subscriber/:jobid', { id:'@jobid' }, {
            getPage: { method:'GET', url:'/admin/api/job/subscriber/:id/:number/:size' },
            updateStatusByBatch: {
                method:'PUT',
                url:'/admin/api/job/subscriber',
                params: {
                    jobId: '@jobId',
                    jobType: '@jobType',
                    before: '@before',
                    after: '@after'
                },
                headers: { 'Content-Type': undefined }
            },
            getSubscliberList: {
                method: 'GET',
                isArray:true,
                url: '/admin/api/job/subscriber/list/:jobId/:jobType'
            }
        });
    }]);
})();