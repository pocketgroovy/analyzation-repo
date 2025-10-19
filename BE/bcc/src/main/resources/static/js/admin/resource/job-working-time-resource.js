(function () {
  'use strict';

  var app = angular.module('BijinApp');
  app.factory('jobWorkingTimeResource', ['$resource', function ($resource) {
    return $resource('/admin/api/operation_detail/:jobId/:modelId', { jobId: '@jobId', modelId: '@modelId' }, {
      getDetail: { method: 'GET', url: '/admin/api/operation_detail/:jobId/:modelId' },
      updateInformation: {
        method: 'PUT',
        url: '/admin/api/operation_detail/:jobId/:modelId',
        headers: { 'Content-Type': "application/json" }
      }
    });
  }]);
})();
