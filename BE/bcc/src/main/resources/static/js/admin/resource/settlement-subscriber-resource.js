(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('settlementSubscriberResource', ['$resource', function($resource) {
        return $resource('/admin/api/settlement/subscriber/:id/:jobId', { id:'@id', jobId:'@jobId' }, {
            getPage: { method:'GET', url:'/admin/api/settlement/subscriber/:id/:jobId/:number/:size' },
            getSubscriberAddFee: { method:'GET', isArray: true ,url:'/admin/api/settlement/subscriber/addfee/:id/:jobType' },
            updateStatusByBatch: {
                method:'PUT',
                url:'/admin/api/settlement/subscriber',
                params: {
                    jobId: '@jobId',
                    jobType: '@jobType',
                    before: '@before',
                    after: '@after'
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();