(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.factory('modelResource', ['$resource', function($resource) {
		return $resource('/admin/api/cast/model/:id', { id:'@id' }, {
			getPage: { method:'GET', url:'/admin/api/cast/model/:number/:size' },
			updatePriority: {
                method:'PUT',
                url:'/admin/api/cast/model/priority/:id',
                id:'@id',
                params: {
                    priority: '@priority'
                },
                headers: { 'Content-Type': undefined }
            },
            deleteModel: {
                method:'PUT',
                url:'/admin/api/cast/model/delete/:id',
                id:'@id',
                headers: { 'Content-Type': undefined }
            },
            outputCsv: { method:'GET', url:'/admin/api/cast/csv' }
		});
	}]);
})();