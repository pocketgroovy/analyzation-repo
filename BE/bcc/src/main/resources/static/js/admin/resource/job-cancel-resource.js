(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('jobCancelResource', ['$resource', function ($resource) {
        return $resource('/admin/api/job-cancel', {}, {
            getPage: {
                method:'GET',
                url:'/admin/api/job-cancel/search'
            },
            getAll: {
                method:'GET',
                url:'/admin/api/job-cancel/all',
                isArray: true
            },
            getDetail: {
                method:'GET',
                url:'/admin/api/job-cancel/:cancelId',
                isArray: false
            },
            updateJobCancel: {
                method: 'PUT',
                url:'/admin/api/job-cancel'
            },
            createJobCancel: {
                method: 'POST',
                url:'/admin/api/job-cancel'
            },
            reject: {
                method: 'PUT',
                url:'/admin/api/job/cancel/reject/:jobCancelId'
            },
            approve: {
                method: 'PUT',
                url:'/admin/api/job/cancel/approve/:jobCancelId'
            },
            getJobDetail: {
                method:'GET',
                url:'/admin/api/job-cancel/job-detail/:jobId',
                isArray: false
            },
        });
    }]);
})();
